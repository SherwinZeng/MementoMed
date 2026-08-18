package com.sherwinzeng.mementomed.workflow.application.speech;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.sherwinzeng.mementomed.event.DomainEventEnvelope;
import com.sherwinzeng.mementomed.event.speech.SpeechGenerationRequestedPayload;
import com.sherwinzeng.mementomed.workflow.application.event.WorkflowDomainEventOutbox;
import com.sherwinzeng.mementomed.workflow.domain.speech.CanonicalMedicalTerm;
import com.sherwinzeng.mementomed.workflow.domain.speech.CanonicalMedicalTermRepository;
import com.sherwinzeng.mementomed.workflow.domain.speech.MedicalTermAudioAsset;
import com.sherwinzeng.mementomed.workflow.domain.speech.MedicalTermAudioAssetRepository;
import com.sherwinzeng.mementomed.workflow.domain.speech.MedicalTermSpeechProfileRepository;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechConfiguration;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechGenerationTask;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechGenerationTaskRepository;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechGenerationTaskStatus;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechRelease;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechReleaseRepository;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechReleaseStatus;

class SpeechReleaseWorkflowApplicationServiceTest {
    private static final Instant NOW = Instant.parse("2026-08-18T01:00:00Z");
    private static final SpeechConfiguration CONFIGURATION = new SpeechConfiguration(
            "aliyun", "cosyvoice-v3-flash", "longxiaochun_v3", "mp3", 24000);

    private final CanonicalMedicalTermRepository canonicalRepository = mock(CanonicalMedicalTermRepository.class);
    private final MedicalTermSpeechProfileRepository profileRepository = mock(
            MedicalTermSpeechProfileRepository.class);
    private final SpeechReleaseRepository releaseRepository = mock(SpeechReleaseRepository.class);
    private final SpeechGenerationTaskRepository taskRepository = mock(SpeechGenerationTaskRepository.class);
    private final MedicalTermAudioAssetRepository assetRepository = mock(MedicalTermAudioAssetRepository.class);
    private final List<DomainEventEnvelope<?>> events = new ArrayList<>();
    private final WorkflowDomainEventOutbox outbox = events::add;
    private final SpeechReleaseWorkflowApplicationService service = new SpeechReleaseWorkflowApplicationService(
            canonicalRepository,
            profileRepository,
            releaseRepository,
            taskRepository,
            assetRepository,
            outbox,
            Clock.fixed(NOW, ZoneOffset.UTC));

    @BeforeEach
    void setUp() {
        when(releaseRepository.findByReleaseVersion(any())).thenReturn(Optional.empty());
        when(profileRepository.findByTermIds(any())).thenReturn(List.of());
        when(assetRepository.findReusableByTermIds(any())).thenReturn(List.of());
    }

    @Test
    void deduplicatesAllDepartmentsAndKeepsCorrectionFromLaterDuplicate() {
        when(canonicalRepository.findByNormalizedEnglish(any())).thenReturn(List.of(
                new CanonicalMedicalTerm(6088L, "myocardial infarction", "myocardial infarction", true)));

        SpeechReleasePlan plan = service.createRelease(new CreateSpeechReleaseCommand(
                "2026.08.18",
                CONFIGURATION,
                List.of(
                        new SpeechReleaseTermCandidate(null, "Myocardial   Infarction", null),
                        new SpeechReleaseTermCandidate(6088L, "myocardial infarction", "myocardial in-farc-tion")),
                "trace-1"));

        assertThat(plan.inputCount()).isEqualTo(2);
        assertThat(plan.canonicalTermCount()).isEqualTo(1);
        assertThat(plan.generationTaskCount()).isEqualTo(1);
        assertThat(events).hasSize(1);
        SpeechGenerationRequestedPayload payload = (SpeechGenerationRequestedPayload) events.get(0).payload();
        assertThat(payload.termId()).isEqualTo(6088L);
        assertThat(payload.speechText()).isEqualTo("myocardial in-farc-tion");
        assertThat(payload.objectKey()).startsWith(
                "medical-vocabulary/releases/2026.08.18/aliyun/cosyvoice-v3-flash/longxiaochun_v3/6088-");

        ArgumentCaptor<Collection<SpeechGenerationTask>> tasks = collectionCaptor();
        verify(taskRepository).insertAll(tasks.capture());
        assertThat(tasks.getValue()).singleElement().satisfies(task -> {
            assertThat(task.status()).isEqualTo(SpeechGenerationTaskStatus.PENDING);
            assertThat(task.speechText()).isEqualTo("myocardial in-farc-tion");
        });
        verify(profileRepository).save(any());
    }

    @Test
    void reusesIdenticalImmutableAssetAndActivatesWithoutCallingGo() {
        CanonicalMedicalTerm term = new CanonicalMedicalTerm(
                6088L, "myocardial infarction", "myocardial infarction", true);
        when(canonicalRepository.findByNormalizedEnglish(any())).thenReturn(List.of(term));
        String contentHash = com.sherwinzeng.mementomed.workflow.domain.speech.SpeechContentFingerprint
                .sha256(term.englishTerm(), CONFIGURATION);
        MedicalTermAudioAsset reusable = new MedicalTermAudioAsset(
                "asset-old",
                "release-old",
                "task-old",
                term.termId(),
                contentHash,
                "medical-vocabulary/releases/old/aliyun/cosyvoice-v3-flash/longxiaochun_v3/6088-old.mp3",
                "etag",
                "checksum",
                1024,
                800,
                "aliyun",
                "cosyvoice-v3-flash",
                "longxiaochun_v3",
                "mp3",
                24000,
                NOW.minusSeconds(60));
        when(assetRepository.findReusableByTermIds(any())).thenReturn(List.of(reusable));

        SpeechReleasePlan plan = service.createRelease(new CreateSpeechReleaseCommand(
                "2026.08.19",
                CONFIGURATION,
                List.of(new SpeechReleaseTermCandidate(6088L, term.englishTerm(), null)),
                "trace-2"));

        assertThat(plan.generationTaskCount()).isZero();
        assertThat(plan.reusedAssetCount()).isEqualTo(1);
        assertThat(events).isEmpty();
        ArgumentCaptor<Collection<SpeechGenerationTask>> tasks = collectionCaptor();
        verify(taskRepository).insertAll(tasks.capture());
        assertThat(tasks.getValue()).singleElement().satisfies(task -> {
            assertThat(task.status()).isEqualTo(SpeechGenerationTaskStatus.REUSED);
            assertThat(task.objectKey()).isEqualTo(reusable.objectKey());
        });
        ArgumentCaptor<SpeechRelease> release = ArgumentCaptor.forClass(SpeechRelease.class);
        verify(releaseRepository).update(release.capture(), any(Long.class));
        assertThat(release.getValue().status()).isEqualTo(SpeechReleaseStatus.VERIFYING);
        verify(releaseRepository, never()).activate(any(), any());
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private ArgumentCaptor<Collection<SpeechGenerationTask>> collectionCaptor() {
        return (ArgumentCaptor) ArgumentCaptor.forClass(Collection.class);
    }
}
