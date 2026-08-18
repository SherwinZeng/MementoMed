package com.sherwinzeng.mementomed.workflow.application.speech;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sherwinzeng.mementomed.common.logging.MementoLogContext;
import com.sherwinzeng.mementomed.event.DomainEventEnvelope;
import com.sherwinzeng.mementomed.event.speech.SpeechEventTypes;
import com.sherwinzeng.mementomed.event.speech.SpeechGenerationRequestedPayload;
import com.sherwinzeng.mementomed.workflow.application.event.WorkflowDomainEventOutbox;
import com.sherwinzeng.mementomed.workflow.application.datasource.WorkflowDataSource;
import com.sherwinzeng.mementomed.workflow.domain.speech.CanonicalMedicalTerm;
import com.sherwinzeng.mementomed.workflow.domain.speech.CanonicalMedicalTermRepository;
import com.sherwinzeng.mementomed.workflow.domain.speech.MedicalTermAudioAsset;
import com.sherwinzeng.mementomed.workflow.domain.speech.MedicalTermAudioAssetRepository;
import com.sherwinzeng.mementomed.workflow.domain.speech.MedicalTermSpeechProfile;
import com.sherwinzeng.mementomed.workflow.domain.speech.MedicalTermSpeechProfileRepository;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechContentFingerprint;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechGenerationTask;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechGenerationTaskRepository;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechObjectKey;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechRelease;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechReleaseRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * Plans one globally deduplicated speech release and atomically records its generation events.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Slf4j
@Service
@WorkflowDataSource("medicalEducation")
public class SpeechReleaseWorkflowApplicationService {
    private final CanonicalMedicalTermRepository canonicalTermRepository;
    private final MedicalTermSpeechProfileRepository speechProfileRepository;
    private final SpeechReleaseRepository releaseRepository;
    private final SpeechGenerationTaskRepository taskRepository;
    private final MedicalTermAudioAssetRepository assetRepository;
    private final WorkflowDomainEventOutbox eventOutbox;
    private final Clock clock;

    @Autowired
    public SpeechReleaseWorkflowApplicationService(
            CanonicalMedicalTermRepository canonicalTermRepository,
            MedicalTermSpeechProfileRepository speechProfileRepository,
            SpeechReleaseRepository releaseRepository,
            SpeechGenerationTaskRepository taskRepository,
            MedicalTermAudioAssetRepository assetRepository,
            WorkflowDomainEventOutbox eventOutbox,
            Clock clock
    ) {
        this.canonicalTermRepository = Objects.requireNonNull(
                canonicalTermRepository, "canonicalTermRepository must not be null");
        this.speechProfileRepository = Objects.requireNonNull(
                speechProfileRepository, "speechProfileRepository must not be null");
        this.releaseRepository = Objects.requireNonNull(releaseRepository, "releaseRepository must not be null");
        this.taskRepository = Objects.requireNonNull(taskRepository, "taskRepository must not be null");
        this.assetRepository = Objects.requireNonNull(assetRepository, "assetRepository must not be null");
        this.eventOutbox = Objects.requireNonNull(eventOutbox, "eventOutbox must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    /**
     * Deduplicates department-spanning term input and creates one task per canonical term.
     *
     * @param command immutable release planning command
     * @return persisted release planning summary
     */
    @Transactional(rollbackFor = Exception.class)
    public SpeechReleasePlan createRelease(CreateSpeechReleaseCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        if (releaseRepository.findByReleaseVersion(command.releaseVersion()).isPresent()) {
            throw new IllegalStateException("Speech release version already exists: " + command.releaseVersion());
        }

        Map<String, SpeechReleaseTermCandidate> deduplicated = deduplicate(command.terms());
        Map<String, CanonicalMedicalTerm> canonicalTerms = loadCanonicalTerms(deduplicated.keySet());
        validateCanonicalTerms(deduplicated, canonicalTerms);

        List<Long> termIds = canonicalTerms.values().stream().map(CanonicalMedicalTerm::termId).toList();
        Map<Long, MedicalTermSpeechProfile> profiles = speechProfileRepository.findByTermIds(termIds)
                .stream()
                .collect(Collectors.toMap(MedicalTermSpeechProfile::termId, Function.identity()));
        persistExplicitSpeechCorrections(deduplicated, canonicalTerms, profiles);

        Map<AssetKey, MedicalTermAudioAsset> reusableAssets = assetRepository
                .findReusableByTermIds(termIds)
                .stream()
                .collect(Collectors.toMap(
                        asset -> new AssetKey(asset.termId(), asset.contentHash()),
                        Function.identity(),
                        (first, ignored) -> first,
                        LinkedHashMap::new
                ));

        Instant now = clock.instant();
        String releaseId = UUID.randomUUID().toString();
        SpeechRelease release = SpeechRelease.create(
                releaseId,
                command.releaseVersion(),
                command.configuration(),
                canonicalTerms.size(),
                now
        );
        releaseRepository.insert(release);

        List<SpeechGenerationTask> tasks = new ArrayList<>(canonicalTerms.size());
        List<MedicalTermAudioAsset> copiedAssets = new ArrayList<>();
        int generationTaskCount = 0;
        for (Map.Entry<String, CanonicalMedicalTerm> entry : canonicalTerms.entrySet()) {
            SpeechReleaseTermCandidate candidate = deduplicated.get(entry.getKey());
            CanonicalMedicalTerm canonicalTerm = entry.getValue();
            String speechText = resolveSpeechText(candidate, canonicalTerm, profiles.get(canonicalTerm.termId()));
            String contentHash = SpeechContentFingerprint.sha256(speechText, command.configuration());
            String taskId = UUID.randomUUID().toString();
            MedicalTermAudioAsset reusable = reusableAssets.get(new AssetKey(canonicalTerm.termId(), contentHash));

            if (reusable != null) {
                SpeechGenerationTask task = SpeechGenerationTask.createReused(
                        taskId, releaseId, canonicalTerm.termId(), speechText, contentHash,
                        reusable.objectKey(), now);
                tasks.add(task);
                copiedAssets.add(reusable.copyForRelease(
                        UUID.randomUUID().toString(), releaseId, taskId, now));
                continue;
            }

            String objectKey = SpeechObjectKey.build(
                    command.releaseVersion(), command.configuration(), canonicalTerm.termId(), contentHash);
            SpeechGenerationTask task = SpeechGenerationTask.create(
                    taskId, releaseId, canonicalTerm.termId(), speechText, contentHash, objectKey, now);
            tasks.add(task);
            generationTaskCount++;
            appendGenerationEvent(command, task, canonicalTerm.termId());
        }

        taskRepository.insertAll(tasks);
        assetRepository.insertAll(copiedAssets);
        long expectedVersion = release.version();
        release.startDispatching(copiedAssets.size(), now);
        releaseRepository.update(release, expectedVersion);

        log.info(
                "{} speech_release_planned traceId={} releaseId={} releaseVersion={} inputCount={} "
                        + "canonicalCount={} generationCount={} reusedCount={}",
                MementoLogContext.LOG_TITLE,
                MementoLogContext.valueOrUnknown(command.traceId()),
                releaseId,
                command.releaseVersion(),
                command.terms().size(),
                canonicalTerms.size(),
                generationTaskCount,
                copiedAssets.size()
        );
        return new SpeechReleasePlan(
                releaseId,
                command.releaseVersion(),
                command.terms().size(),
                canonicalTerms.size(),
                generationTaskCount,
                copiedAssets.size()
        );
    }

    private Map<String, SpeechReleaseTermCandidate> deduplicate(List<SpeechReleaseTermCandidate> candidates) {
        Map<String, SpeechReleaseTermCandidate> deduplicated = new LinkedHashMap<>();
        for (SpeechReleaseTermCandidate candidate : candidates) {
            String normalized = MedicalEnglishNormalizer.normalize(candidate.englishTerm());
            deduplicated.compute(normalized, (key, existing) -> existing == null
                    ? candidate
                    : mergeDuplicateCandidate(normalized, existing, candidate));
        }
        return deduplicated;
    }

    private SpeechReleaseTermCandidate mergeDuplicateCandidate(
            String normalized,
            SpeechReleaseTermCandidate existing,
            SpeechReleaseTermCandidate duplicate
    ) {
        if (existing.termId() != null && duplicate.termId() != null
                && !existing.termId().equals(duplicate.termId())) {
            throw new IllegalArgumentException("Duplicate English term has conflicting termId: " + normalized);
        }
        if (existing.speechText() != null && duplicate.speechText() != null
                && !existing.speechText().equals(duplicate.speechText())) {
            throw new IllegalArgumentException("Duplicate English term has conflicting speechText: " + normalized);
        }
        return new SpeechReleaseTermCandidate(
                existing.termId() == null ? duplicate.termId() : existing.termId(),
                existing.englishTerm(),
                existing.speechText() == null ? duplicate.speechText() : existing.speechText());
    }

    private Map<String, CanonicalMedicalTerm> loadCanonicalTerms(Collection<String> normalizedEnglishTerms) {
        return canonicalTermRepository.findByNormalizedEnglish(normalizedEnglishTerms)
                .stream()
                .collect(Collectors.toMap(
                        CanonicalMedicalTerm::normalizedEnglish,
                        Function.identity(),
                        (left, right) -> left,
                        LinkedHashMap::new
                ));
    }

    private void validateCanonicalTerms(
            Map<String, SpeechReleaseTermCandidate> candidates,
            Map<String, CanonicalMedicalTerm> canonicalTerms
    ) {
        List<String> missing = candidates.keySet().stream().filter(key -> !canonicalTerms.containsKey(key)).toList();
        if (!missing.isEmpty()) {
            throw new IllegalArgumentException("Canonical medical terms do not exist: " + missing);
        }
        candidates.forEach((normalized, candidate) -> {
            CanonicalMedicalTerm canonical = canonicalTerms.get(normalized);
            if (!canonical.enabled()) {
                throw new IllegalArgumentException("Canonical medical term is disabled: " + canonical.termId());
            }
            if (candidate.termId() != null && candidate.termId() != canonical.termId()) {
                throw new IllegalArgumentException("Canonical medical term id mismatch: " + normalized);
            }
        });
    }

    private void persistExplicitSpeechCorrections(
            Map<String, SpeechReleaseTermCandidate> candidates,
            Map<String, CanonicalMedicalTerm> canonicalTerms,
            Map<Long, MedicalTermSpeechProfile> profiles
    ) {
        candidates.forEach((normalized, candidate) -> {
            if (candidate.speechText() == null) {
                return;
            }
            CanonicalMedicalTerm term = canonicalTerms.get(normalized);
            MedicalTermSpeechProfile existing = profiles.get(term.termId());
            if (existing != null && existing.speechText().equals(candidate.speechText())) {
                return;
            }
            long revision = existing == null ? 1 : existing.revision() + 1;
            MedicalTermSpeechProfile profile = new MedicalTermSpeechProfile(
                    term.termId(), candidate.speechText(), revision);
            speechProfileRepository.save(profile);
            profiles.put(term.termId(), profile);
        });
    }

    private String resolveSpeechText(
            SpeechReleaseTermCandidate candidate,
            CanonicalMedicalTerm canonicalTerm,
            MedicalTermSpeechProfile profile
    ) {
        if (candidate.speechText() != null) {
            return candidate.speechText();
        }
        return profile == null ? canonicalTerm.englishTerm() : profile.speechText();
    }

    private void appendGenerationEvent(
            CreateSpeechReleaseCommand command,
            SpeechGenerationTask task,
            long termId
    ) {
        SpeechGenerationRequestedPayload payload = new SpeechGenerationRequestedPayload(
                task.taskId(),
                command.releaseVersion(),
                termId,
                task.speechText(),
                command.configuration().provider(),
                command.configuration().model(),
                command.configuration().voice(),
                command.configuration().format(),
                command.configuration().sampleRate(),
                task.contentHash(),
                task.objectKey()
        );
        eventOutbox.append(DomainEventEnvelope.create(
                SpeechEventTypes.GENERATION_REQUESTED,
                SpeechEventTypes.VERSION_1,
                "SpeechGenerationTask",
                task.taskId(),
                command.traceId(),
                payload
        ));
    }

    private record AssetKey(long termId, String contentHash) {
    }
}
