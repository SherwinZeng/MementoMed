package com.sherwinzeng.mementomed.education.domain.session;

import java.time.Duration;
import java.util.Objects;

import com.sherwinzeng.mementomed.education.domain.study.PracticeFeedback;

/**
 * One immutable learner response retained in the durable feedback audit trail.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record BufferedStudyFeedback(
        String attemptId,
        String itemId,
        int presentationNumber,
        PracticeFeedback feedback,
        Duration responseDuration,
        boolean hintUsed
) {
    public BufferedStudyFeedback {
        attemptId = requireNotBlank(attemptId, "attemptId");
        itemId = requireNotBlank(itemId, "itemId");
        if (presentationNumber <= 0) {
            throw new IllegalArgumentException("presentationNumber must be positive");
        }
        feedback = Objects.requireNonNull(feedback, "feedback must not be null");
        responseDuration = Objects.requireNonNull(responseDuration, "responseDuration must not be null");
        if (responseDuration.isNegative() || responseDuration.compareTo(Duration.ofHours(1)) > 0) {
            throw new IllegalArgumentException("responseDuration must be between zero and one hour");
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
