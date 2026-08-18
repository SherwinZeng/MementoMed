package com.sherwinzeng.mementomed.education.domain.session;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Durable audit aggregate for one client-buffered study feedback batch.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public final class StudyFeedbackBatch {
    public static final int MAX_ATTEMPT_COUNT = 50;
    private static final int MAX_RETRY_COUNT = 8;
    private static final Duration MAX_RETRY_DELAY = Duration.ofMinutes(5);

    private final String batchId;
    private final Long learnerId;
    private final String sessionId;
    private final String requestHash;
    private final long expectedSessionVersion;
    private final List<BufferedStudyFeedback> attempts;
    private Status status;
    private int retryCount;
    private int acceptedCount;
    private int duplicateCount;
    private String failureReason;
    private final Instant receivedAt;
    private Instant nextAttemptAt;
    private Instant processedAt;

    private StudyFeedbackBatch(
            String batchId,
            Long learnerId,
            String sessionId,
            String requestHash,
            long expectedSessionVersion,
            List<BufferedStudyFeedback> attempts,
            Status status,
            int retryCount,
            int acceptedCount,
            int duplicateCount,
            String failureReason,
            Instant receivedAt,
            Instant nextAttemptAt,
            Instant processedAt
    ) {
        this.batchId = requireNotBlank(batchId, "batchId");
        this.learnerId = requirePositive(learnerId, "learnerId");
        this.sessionId = requireNotBlank(sessionId, "sessionId");
        this.requestHash = requireNotBlank(requestHash, "requestHash");
        if (expectedSessionVersion <= 0) {
            throw new IllegalArgumentException("expectedSessionVersion must be positive");
        }
        this.expectedSessionVersion = expectedSessionVersion;
        this.attempts = validateAttempts(attempts);
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.retryCount = requireNonNegative(retryCount, "retryCount");
        this.acceptedCount = requireNonNegative(acceptedCount, "acceptedCount");
        this.duplicateCount = requireNonNegative(duplicateCount, "duplicateCount");
        if (acceptedCount + duplicateCount > this.attempts.size()) {
            throw new IllegalArgumentException("Processed feedback counts exceed attempt count");
        }
        this.failureReason = normalizeOptional(failureReason);
        this.receivedAt = Objects.requireNonNull(receivedAt, "receivedAt must not be null");
        this.nextAttemptAt = Objects.requireNonNull(nextAttemptAt, "nextAttemptAt must not be null");
        this.processedAt = processedAt;
    }

    public static StudyFeedbackBatch receive(
            String batchId,
            Long learnerId,
            String sessionId,
            String requestHash,
            long expectedSessionVersion,
            List<BufferedStudyFeedback> attempts,
            Instant receivedAt
    ) {
        return new StudyFeedbackBatch(
                batchId,
                learnerId,
                sessionId,
                requestHash,
                expectedSessionVersion,
                attempts,
                Status.RECEIVED,
                0,
                0,
                0,
                null,
                receivedAt,
                receivedAt,
                null
        );
    }

    public static StudyFeedbackBatch rehydrate(
            String batchId,
            Long learnerId,
            String sessionId,
            String requestHash,
            long expectedSessionVersion,
            List<BufferedStudyFeedback> attempts,
            Status status,
            int retryCount,
            int acceptedCount,
            int duplicateCount,
            String failureReason,
            Instant receivedAt,
            Instant nextAttemptAt,
            Instant processedAt
    ) {
        return new StudyFeedbackBatch(
                batchId,
                learnerId,
                sessionId,
                requestHash,
                expectedSessionVersion,
                attempts,
                status,
                retryCount,
                acceptedCount,
                duplicateCount,
                failureReason,
                receivedAt,
                nextAttemptAt,
                processedAt
        );
    }

    public void startProcessing(Instant now) {
        Objects.requireNonNull(now, "now must not be null");
        if (!readyAt(now)) {
            throw new IllegalStateException("Feedback batch is not ready for processing");
        }
        status = Status.PROCESSING;
        failureReason = null;
    }

    public void complete(int acceptedCount, int duplicateCount, Instant processedAt) {
        requireStatus(Status.PROCESSING);
        if (acceptedCount < 0 || duplicateCount < 0 || acceptedCount + duplicateCount != attempts.size()) {
            throw new IllegalArgumentException("Every buffered attempt must have one processing outcome");
        }
        this.acceptedCount = acceptedCount;
        this.duplicateCount = duplicateCount;
        this.processedAt = Objects.requireNonNull(processedAt, "processedAt must not be null");
        this.status = Status.PROCESSED;
    }

    public void fail(Instant failedAt, String failureReason, boolean permanent) {
        Objects.requireNonNull(failedAt, "failedAt must not be null");
        if (status != Status.RECEIVED && status != Status.PROCESSING && status != Status.FAILED) {
            throw new IllegalStateException("Feedback batch cannot fail from status " + status);
        }
        this.failureReason = requireNotBlank(failureReason, "failureReason");
        retryCount++;
        if (permanent || retryCount >= MAX_RETRY_COUNT) {
            status = Status.DEAD_LETTER;
            nextAttemptAt = failedAt;
            return;
        }
        status = Status.FAILED;
        long delaySeconds = Math.min(1L << Math.min(retryCount, 8), MAX_RETRY_DELAY.toSeconds());
        nextAttemptAt = failedAt.plusSeconds(delaySeconds);
    }

    public void replayDeadLetter(Instant replayedAt) {
        requireStatus(Status.DEAD_LETTER);
        this.status = Status.RECEIVED;
        this.retryCount = 0;
        this.failureReason = null;
        this.nextAttemptAt = Objects.requireNonNull(replayedAt, "replayedAt must not be null");
    }

    public boolean readyAt(Instant now) {
        return (status == Status.RECEIVED || status == Status.FAILED) && !nextAttemptAt.isAfter(now);
    }

    private void requireStatus(Status expected) {
        if (status != expected) {
            throw new IllegalStateException("Expected feedback batch status " + expected + " but was " + status);
        }
    }

    private static List<BufferedStudyFeedback> validateAttempts(List<BufferedStudyFeedback> attempts) {
        List<BufferedStudyFeedback> copy = List.copyOf(Objects.requireNonNull(attempts, "attempts must not be null"));
        if (copy.isEmpty() || copy.size() > MAX_ATTEMPT_COUNT) {
            throw new IllegalArgumentException("attempts must contain between 1 and " + MAX_ATTEMPT_COUNT + " items");
        }
        Set<String> attemptIds = new HashSet<>();
        Set<String> presentations = new HashSet<>();
        Map<String, Integer> lastPresentationByItem = new HashMap<>();
        for (BufferedStudyFeedback attempt : copy) {
            Objects.requireNonNull(attempt, "attempt must not be null");
            if (!attemptIds.add(attempt.attemptId())) {
                throw new IllegalArgumentException("attemptId must be unique inside one batch");
            }
            if (!presentations.add(attempt.itemId() + ':' + attempt.presentationNumber())) {
                throw new IllegalArgumentException("item presentation must be unique inside one batch");
            }
            Integer previous = lastPresentationByItem.put(attempt.itemId(), attempt.presentationNumber());
            if (previous != null && attempt.presentationNumber() != previous + 1) {
                throw new IllegalArgumentException("item presentations must be consecutive inside one batch");
            }
        }
        return copy;
    }

    private static int requireNonNegative(int value, String fieldName) {
        if (value < 0) {
            throw new IllegalArgumentException(fieldName + " must not be negative");
        }
        return value;
    }

    private static Long requirePositive(Long value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        if (value <= 0) {
            throw new IllegalArgumentException(fieldName + " must be positive");
        }
        return value;
    }

    private static String requireNotBlank(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value;
    }

    private static String normalizeOptional(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    public String batchId() { return batchId; }
    public Long learnerId() { return learnerId; }
    public String sessionId() { return sessionId; }
    public String requestHash() { return requestHash; }
    public long expectedSessionVersion() { return expectedSessionVersion; }
    public List<BufferedStudyFeedback> attempts() { return attempts; }
    public Status status() { return status; }
    public int retryCount() { return retryCount; }
    public int acceptedCount() { return acceptedCount; }
    public int duplicateCount() { return duplicateCount; }
    public String failureReason() { return failureReason; }
    public Instant receivedAt() { return receivedAt; }
    public Instant nextAttemptAt() { return nextAttemptAt; }
    public Instant processedAt() { return processedAt; }

    public enum Status {
        RECEIVED,
        PROCESSING,
        PROCESSED,
        FAILED,
        DEAD_LETTER
    }
}
