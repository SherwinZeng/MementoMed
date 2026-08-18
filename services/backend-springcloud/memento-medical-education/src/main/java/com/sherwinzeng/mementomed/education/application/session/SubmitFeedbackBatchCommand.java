package com.sherwinzeng.mementomed.education.application.session;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Authenticated and idempotent batch of study-card feedback.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record SubmitFeedbackBatchCommand(
        Long learnerId,
        String sessionId,
        String batchId,
        long expectedSessionVersion,
        List<FeedbackAttemptCommand> attempts
) {
    public static final int MAX_BATCH_SIZE = 50;

    public SubmitFeedbackBatchCommand {
        if (learnerId == null || learnerId <= 0) {
            throw new IllegalArgumentException("learnerId must be positive");
        }
        sessionId = requireNotBlank(sessionId, "sessionId");
        batchId = requireNotBlank(batchId, "batchId");
        if (expectedSessionVersion <= 0) {
            throw new IllegalArgumentException("expectedSessionVersion must be positive");
        }
        attempts = List.copyOf(Objects.requireNonNull(attempts, "attempts must not be null"));
        if (attempts.isEmpty() || attempts.size() > MAX_BATCH_SIZE) {
            throw new IllegalArgumentException("attempts must contain between 1 and " + MAX_BATCH_SIZE + " items");
        }
        validateUniqueAttempts(attempts);
    }

    private static void validateUniqueAttempts(List<FeedbackAttemptCommand> attempts) {
        Set<String> attemptIds = new HashSet<>();
        Set<String> presentations = new HashSet<>();
        Map<String, Integer> lastPresentationByItem = new HashMap<>();
        for (FeedbackAttemptCommand attempt : attempts) {
            Objects.requireNonNull(attempt, "attempt must not be null");
            if (!attemptIds.add(attempt.attemptId())) {
                throw new IllegalArgumentException("Duplicate attemptId in one feedback batch");
            }
            if (!presentations.add(attempt.itemId() + ':' + attempt.presentationNumber())) {
                throw new IllegalArgumentException("Duplicate item presentation in one feedback batch");
            }
            Integer previous = lastPresentationByItem.put(attempt.itemId(), attempt.presentationNumber());
            if (previous != null && attempt.presentationNumber() != previous + 1) {
                throw new IllegalArgumentException("Item presentations must be consecutive inside one batch");
            }
        }
    }

    private static String requireNotBlank(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value;
    }
}
