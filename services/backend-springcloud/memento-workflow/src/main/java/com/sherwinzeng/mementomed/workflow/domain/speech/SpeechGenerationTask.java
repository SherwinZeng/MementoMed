package com.sherwinzeng.mementomed.workflow.domain.speech;

import java.time.Instant;
import java.util.Objects;

import lombok.Getter;
import lombok.experimental.Accessors;

/**
 * Entity tracking one canonical term inside an immutable speech release.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Accessors(fluent = true)
public final class SpeechGenerationTask {
    private final String taskId;
    private final String releaseId;
    private final long termId;
    private final String speechText;
    private final String contentHash;
    private final String objectKey;
    private final Instant createdAt;
    private SpeechGenerationTaskStatus status;
    private String failureCode;
    private String failureMessage;
    private String providerRequestId;
    private Instant dispatchedAt;
    private Instant completedAt;
    private Instant updatedAt;

    private SpeechGenerationTask(
            String taskId,
            String releaseId,
            long termId,
            String speechText,
            String contentHash,
            String objectKey,
            SpeechGenerationTaskStatus status,
            String failureCode,
            String failureMessage,
            String providerRequestId,
            Instant dispatchedAt,
            Instant completedAt,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.taskId = requireText(taskId, "taskId");
        this.releaseId = requireText(releaseId, "releaseId");
        if (termId <= 0) {
            throw new IllegalArgumentException("termId must be positive");
        }
        this.termId = termId;
        this.speechText = requireText(speechText, "speechText");
        this.contentHash = requireText(contentHash, "contentHash");
        this.objectKey = requireText(objectKey, "objectKey");
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.failureCode = optionalText(failureCode);
        this.failureMessage = optionalText(failureMessage);
        this.providerRequestId = optionalText(providerRequestId);
        this.dispatchedAt = dispatchedAt;
        this.completedAt = completedAt;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt must not be null");
    }

    public static SpeechGenerationTask create(
            String taskId,
            String releaseId,
            long termId,
            String speechText,
            String contentHash,
            String objectKey,
            Instant now
    ) {
        return rehydrate(
                taskId, releaseId, termId, speechText, contentHash, objectKey,
                SpeechGenerationTaskStatus.PENDING, null, null, null, null, null, now, now);
    }

    public static SpeechGenerationTask createReused(
            String taskId,
            String releaseId,
            long termId,
            String speechText,
            String contentHash,
            String objectKey,
            Instant now
    ) {
        return rehydrate(
                taskId, releaseId, termId, speechText, contentHash, objectKey,
                SpeechGenerationTaskStatus.REUSED, null, null, null, now, now, now, now);
    }

    public static SpeechGenerationTask rehydrate(
            String taskId,
            String releaseId,
            long termId,
            String speechText,
            String contentHash,
            String objectKey,
            SpeechGenerationTaskStatus status,
            String failureCode,
            String failureMessage,
            String providerRequestId,
            Instant dispatchedAt,
            Instant completedAt,
            Instant createdAt,
            Instant updatedAt
    ) {
        return new SpeechGenerationTask(
                taskId, releaseId, termId, speechText, contentHash, objectKey, status,
                failureCode, failureMessage, providerRequestId, dispatchedAt, completedAt, createdAt, updatedAt);
    }

    public void markDispatched(Instant now) {
        if (status == SpeechGenerationTaskStatus.PENDING) {
            status = SpeechGenerationTaskStatus.DISPATCHED;
            dispatchedAt = Objects.requireNonNull(now, "now must not be null");
            updatedAt = now;
        }
    }

    public void markSucceeded(String resultProviderRequestId, Instant now) {
        if (status == SpeechGenerationTaskStatus.SUCCEEDED || status == SpeechGenerationTaskStatus.REUSED) {
            return;
        }
        if (status != SpeechGenerationTaskStatus.PENDING && status != SpeechGenerationTaskStatus.DISPATCHED) {
            throw new IllegalStateException("Speech task cannot succeed from status " + status);
        }
        status = SpeechGenerationTaskStatus.SUCCEEDED;
        providerRequestId = optionalText(resultProviderRequestId);
        completedAt = Objects.requireNonNull(now, "now must not be null");
        updatedAt = now;
        failureCode = null;
        failureMessage = null;
    }

    public void markFailed(String code, String message, String resultProviderRequestId, Instant now) {
        if (status == SpeechGenerationTaskStatus.FAILED) {
            return;
        }
        if (status != SpeechGenerationTaskStatus.PENDING && status != SpeechGenerationTaskStatus.DISPATCHED) {
            throw new IllegalStateException("Speech task cannot fail from status " + status);
        }
        status = SpeechGenerationTaskStatus.FAILED;
        failureCode = requireText(code, "failureCode");
        failureMessage = requireText(message, "failureMessage");
        providerRequestId = optionalText(resultProviderRequestId);
        completedAt = Objects.requireNonNull(now, "now must not be null");
        updatedAt = now;
    }

    private static String requireText(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        String normalized = value.strip();
        if (normalized.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return normalized;
    }

    private static String optionalText(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }
}
