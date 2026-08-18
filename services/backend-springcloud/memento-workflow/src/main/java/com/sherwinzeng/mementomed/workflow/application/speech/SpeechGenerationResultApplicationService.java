package com.sherwinzeng.mementomed.workflow.application.speech;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sherwinzeng.mementomed.common.logging.MementoLogContext;
import com.sherwinzeng.mementomed.event.speech.SpeechAssetGeneratedPayload;
import com.sherwinzeng.mementomed.event.speech.SpeechAssetGenerationFailedPayload;
import com.sherwinzeng.mementomed.workflow.application.event.WorkflowInbox;
import com.sherwinzeng.mementomed.workflow.application.datasource.WorkflowDataSource;
import com.sherwinzeng.mementomed.workflow.domain.speech.MedicalTermAudioAsset;
import com.sherwinzeng.mementomed.workflow.domain.speech.MedicalTermAudioAssetRepository;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechConfiguration;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechGenerationTask;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechGenerationTaskRepository;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechGenerationTaskStatus;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechRelease;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechReleaseRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * Idempotently records Go speech worker results and atomically activates complete releases.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Slf4j
@Service
@WorkflowDataSource("medicalEducation")
public class SpeechGenerationResultApplicationService {
    private final WorkflowInbox inbox;
    private final SpeechReleaseRepository releaseRepository;
    private final SpeechGenerationTaskRepository taskRepository;
    private final MedicalTermAudioAssetRepository assetRepository;
    private final Clock clock;

    @Autowired
    public SpeechGenerationResultApplicationService(
            WorkflowInbox inbox,
            SpeechReleaseRepository releaseRepository,
            SpeechGenerationTaskRepository taskRepository,
            MedicalTermAudioAssetRepository assetRepository,
            Clock clock
    ) {
        this.inbox = Objects.requireNonNull(inbox, "inbox must not be null");
        this.releaseRepository = Objects.requireNonNull(releaseRepository, "releaseRepository must not be null");
        this.taskRepository = Objects.requireNonNull(taskRepository, "taskRepository must not be null");
        this.assetRepository = Objects.requireNonNull(assetRepository, "assetRepository must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    @Transactional(rollbackFor = Exception.class)
    public void recordGenerated(
            String eventId,
            String eventType,
            String traceId,
            SpeechAssetGeneratedPayload payload
    ) {
        Objects.requireNonNull(payload, "payload must not be null");
        if (!inbox.begin(eventId, eventType, payload.taskId())) {
            log.info("{} duplicate_speech_result_ignored traceId={} eventId={} taskId={}",
                    MementoLogContext.LOG_TITLE,
                    MementoLogContext.valueOrUnknown(traceId),
                    eventId,
                    payload.taskId());
            return;
        }

        SpeechGenerationTask task = requiredTask(payload.taskId());
        SpeechRelease release = requiredRelease(task.releaseId());
        validateGeneratedResult(task, release, payload);
        if (task.status() == SpeechGenerationTaskStatus.SUCCEEDED
                || task.status() == SpeechGenerationTaskStatus.REUSED) {
            inbox.markProcessed(eventId);
            return;
        }

        Instant now = clock.instant();
        MedicalTermAudioAsset asset = new MedicalTermAudioAsset(
                UUID.randomUUID().toString(),
                release.releaseId(),
                task.taskId(),
                task.termId(),
                payload.contentHash(),
                payload.objectKey(),
                payload.etag(),
                payload.checksum(),
                payload.contentLength(),
                payload.durationMs(),
                payload.provider(),
                payload.model(),
                payload.voice(),
                payload.format(),
                payload.sampleRate(),
                now
        );
        assetRepository.insertAll(List.of(asset));
        task.markSucceeded(payload.providerRequestId(), now);
        taskRepository.update(task);

        long expectedReleaseVersion = release.version();
        release.recordGenerated(now);
        releaseRepository.update(release, expectedReleaseVersion);
        inbox.markProcessed(eventId);

        log.info("{} speech_asset_recorded traceId={} eventId={} taskId={} termId={} "
                        + "releaseVersion={} objectKey={} releaseStatus={}",
                MementoLogContext.LOG_TITLE,
                MementoLogContext.valueOrUnknown(traceId),
                eventId,
                task.taskId(),
                task.termId(),
                release.releaseVersion(),
                asset.objectKey(),
                release.status());
    }

    @Transactional(rollbackFor = Exception.class)
    public void recordFailed(
            String eventId,
            String eventType,
            String traceId,
            SpeechAssetGenerationFailedPayload payload
    ) {
        Objects.requireNonNull(payload, "payload must not be null");
        if (!inbox.begin(eventId, eventType, payload.taskId())) {
            log.info("{} duplicate_speech_failure_ignored traceId={} eventId={} taskId={}",
                    MementoLogContext.LOG_TITLE,
                    MementoLogContext.valueOrUnknown(traceId),
                    eventId,
                    payload.taskId());
            return;
        }

        SpeechGenerationTask task = requiredTask(payload.taskId());
        SpeechRelease release = requiredRelease(task.releaseId());
        validateFailedResult(task, release, payload);
        if (task.status() == SpeechGenerationTaskStatus.FAILED) {
            inbox.markProcessed(eventId);
            return;
        }

        Instant now = clock.instant();
        task.markFailed(payload.errorCode(), payload.errorMessage(), payload.providerRequestId(), now);
        taskRepository.update(task);
        long expectedReleaseVersion = release.version();
        release.recordFailure(now);
        releaseRepository.update(release, expectedReleaseVersion);
        inbox.markProcessed(eventId);

        log.error("{} speech_generation_failed traceId={} eventId={} taskId={} termId={} "
                        + "releaseVersion={} errorCode={} retryable={} attempt={} releaseStatus={}",
                MementoLogContext.LOG_TITLE,
                MementoLogContext.valueOrUnknown(traceId),
                eventId,
                task.taskId(),
                task.termId(),
                release.releaseVersion(),
                payload.errorCode(),
                payload.retryable(),
                payload.attempt(),
                release.status());
    }

    private SpeechGenerationTask requiredTask(String taskId) {
        return taskRepository.findByIdForUpdate(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Speech generation task does not exist: " + taskId));
    }

    private SpeechRelease requiredRelease(String releaseId) {
        return releaseRepository.findByIdForUpdate(releaseId)
                .orElseThrow(() -> new IllegalArgumentException("Speech release does not exist: " + releaseId));
    }

    private void validateGeneratedResult(
            SpeechGenerationTask task,
            SpeechRelease release,
            SpeechAssetGeneratedPayload payload
    ) {
        validateTaskIdentity(task, release, payload.releaseVersion(), payload.termId(), payload.contentHash());
        if (!task.speechText().equals(payload.speechText())) {
            throw new IllegalArgumentException("Speech result speechText does not match its task snapshot");
        }
        if (!task.objectKey().equals(payload.objectKey())) {
            throw new IllegalArgumentException("Speech result objectKey does not match its deterministic task key");
        }
        SpeechConfiguration resultConfiguration = new SpeechConfiguration(
                payload.provider(), payload.model(), payload.voice(), payload.format(), payload.sampleRate());
        if (!release.configuration().equals(resultConfiguration)) {
            throw new IllegalArgumentException("Speech result configuration does not match its release");
        }
    }

    private void validateFailedResult(
            SpeechGenerationTask task,
            SpeechRelease release,
            SpeechAssetGenerationFailedPayload payload
    ) {
        validateTaskIdentity(task, release, payload.releaseVersion(), payload.termId(), payload.contentHash());
    }

    private void validateTaskIdentity(
            SpeechGenerationTask task,
            SpeechRelease release,
            String releaseVersion,
            long termId,
            String contentHash
    ) {
        if (!release.releaseVersion().equals(releaseVersion)
                || task.termId() != termId
                || !task.contentHash().equals(contentHash)) {
            throw new IllegalArgumentException("Speech worker result does not match its immutable task snapshot");
        }
    }

}
