package com.sherwinzeng.mementomed.workflow.domain.speech;

import java.time.Instant;
import java.util.Objects;

import lombok.Getter;
import lombok.experimental.Accessors;

/**
 * Aggregate root protecting versioned speech release counters and activation invariants.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Accessors(fluent = true)
public final class SpeechRelease {
    private final String releaseId;
    private final String releaseVersion;
    private final SpeechConfiguration configuration;
    private final int totalTaskCount;
    private final Instant createdAt;
    private SpeechReleaseStatus status;
    private int succeededTaskCount;
    private int reusedTaskCount;
    private int failedTaskCount;
    private Instant activatedAt;
    private Instant updatedAt;
    private long version;

    private SpeechRelease(
            String releaseId,
            String releaseVersion,
            SpeechConfiguration configuration,
            SpeechReleaseStatus status,
            int totalTaskCount,
            int succeededTaskCount,
            int reusedTaskCount,
            int failedTaskCount,
            Instant activatedAt,
            Instant createdAt,
            Instant updatedAt,
            long version
    ) {
        this.releaseId = requireText(releaseId, "releaseId");
        this.releaseVersion = requireText(releaseVersion, "releaseVersion");
        this.configuration = Objects.requireNonNull(configuration, "configuration must not be null");
        this.status = Objects.requireNonNull(status, "status must not be null");
        if (totalTaskCount <= 0) {
            throw new IllegalArgumentException("totalTaskCount must be positive");
        }
        validateCounters(totalTaskCount, succeededTaskCount, reusedTaskCount, failedTaskCount);
        this.totalTaskCount = totalTaskCount;
        this.succeededTaskCount = succeededTaskCount;
        this.reusedTaskCount = reusedTaskCount;
        this.failedTaskCount = failedTaskCount;
        this.activatedAt = activatedAt;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt must not be null");
        if (version < 0) {
            throw new IllegalArgumentException("version must not be negative");
        }
        this.version = version;
    }

    public static SpeechRelease create(
            String releaseId,
            String releaseVersion,
            SpeechConfiguration configuration,
            int totalTaskCount,
            Instant now
    ) {
        return new SpeechRelease(
                releaseId,
                releaseVersion,
                configuration,
                SpeechReleaseStatus.CREATED,
                totalTaskCount,
                0,
                0,
                0,
                null,
                now,
                now,
                0
        );
    }

    public static SpeechRelease rehydrate(
            String releaseId,
            String releaseVersion,
            SpeechConfiguration configuration,
            SpeechReleaseStatus status,
            int totalTaskCount,
            int succeededTaskCount,
            int reusedTaskCount,
            int failedTaskCount,
            Instant activatedAt,
            Instant createdAt,
            Instant updatedAt,
            long version
    ) {
        return new SpeechRelease(
                releaseId,
                releaseVersion,
                configuration,
                status,
                totalTaskCount,
                succeededTaskCount,
                reusedTaskCount,
                failedTaskCount,
                activatedAt,
                createdAt,
                updatedAt,
                version
        );
    }

    public void startDispatching(int reusedCount, Instant now) {
        requireStatus(SpeechReleaseStatus.CREATED);
        if (reusedCount < 0 || reusedCount > totalTaskCount) {
            throw new IllegalArgumentException("reusedCount is outside the release task range");
        }
        reusedTaskCount = reusedCount;
        status = reusedTaskCount == totalTaskCount
                ? SpeechReleaseStatus.VERIFYING
                : SpeechReleaseStatus.DISPATCHING;
        touch(now);
    }

    public void markGenerating(Instant now) {
        if (status == SpeechReleaseStatus.DISPATCHING) {
            status = SpeechReleaseStatus.GENERATING;
            touch(now);
        }
    }

    public void recordGenerated(Instant now) {
        requireResultAcceptingStatus();
        if (readyTaskCount() + failedTaskCount >= totalTaskCount) {
            throw new IllegalStateException("Speech release already has terminal results for every task");
        }
        succeededTaskCount++;
        status = failedTaskCount > 0
                ? SpeechReleaseStatus.PARTIAL_FAILED
                : readyTaskCount() == totalTaskCount
                        ? SpeechReleaseStatus.VERIFYING
                        : SpeechReleaseStatus.GENERATING;
        touch(now);
    }

    public void recordFailure(Instant now) {
        requireResultAcceptingStatus();
        if (readyTaskCount() + failedTaskCount >= totalTaskCount) {
            throw new IllegalStateException("Speech release already has terminal results for every task");
        }
        failedTaskCount++;
        status = SpeechReleaseStatus.PARTIAL_FAILED;
        touch(now);
    }

    public void activate(Instant now) {
        requireStatus(SpeechReleaseStatus.VERIFYING);
        if (readyTaskCount() != totalTaskCount || failedTaskCount != 0) {
            throw new IllegalStateException("Speech release cannot activate before every asset is ready");
        }
        status = SpeechReleaseStatus.ACTIVATED;
        activatedAt = Objects.requireNonNull(now, "now must not be null");
        touch(now);
    }

    public void cancel(Instant now) {
        if (status == SpeechReleaseStatus.CANCELLED) {
            return;
        }
        if (status == SpeechReleaseStatus.ACTIVATED) {
            throw new IllegalStateException("An activated speech release cannot be cancelled");
        }
        status = SpeechReleaseStatus.CANCELLED;
        touch(now);
    }

    public int readyTaskCount() {
        return succeededTaskCount + reusedTaskCount;
    }

    private void requireResultAcceptingStatus() {
        if (status != SpeechReleaseStatus.DISPATCHING
                && status != SpeechReleaseStatus.GENERATING
                && status != SpeechReleaseStatus.PARTIAL_FAILED) {
            throw new IllegalStateException("Speech release does not accept task results in status " + status);
        }
    }

    private void requireStatus(SpeechReleaseStatus expected) {
        if (status != expected) {
            throw new IllegalStateException("Expected speech release status " + expected + " but was " + status);
        }
    }

    private void touch(Instant now) {
        updatedAt = Objects.requireNonNull(now, "now must not be null");
        version++;
    }

    private static void validateCounters(int total, int succeeded, int reused, int failed) {
        if (succeeded < 0 || reused < 0 || failed < 0 || succeeded + reused + failed > total) {
            throw new IllegalArgumentException("Speech release counters are invalid");
        }
    }

    private static String requireText(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        String normalized = value.strip();
        if (normalized.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return normalized;
    }
}
