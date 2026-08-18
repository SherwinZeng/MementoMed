package com.sherwinzeng.mementomed.education.application.session;

import java.time.Instant;

/**
 * Processing result for one idempotent attempt in a feedback batch.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record FeedbackAttemptResult(
        String attemptId,
        String itemId,
        Long termId,
        String outcome,
        int presentationCount,
        int learningStep,
        int requiredLearningSteps,
        int reinsertAfterCards,
        Instant nextReviewAt,
        int practiceCount,
        int lapseCount
) {
}
