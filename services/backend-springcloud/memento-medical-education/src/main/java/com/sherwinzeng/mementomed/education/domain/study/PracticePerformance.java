package com.sherwinzeng.mementomed.education.domain.study;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

public record PracticePerformance(
        boolean correct,
        PracticeFeedback feedback,
        BigDecimal score,
        Duration responseDuration,
        boolean hintUsed,
        Instant practicedAt
) {
    private static final BigDecimal MIN_SCORE = BigDecimal.ZERO;
    private static final BigDecimal MAX_SCORE = BigDecimal.valueOf(100);

    public PracticePerformance {
        feedback = Objects.requireNonNull(feedback, "feedback must not be null");
        score = normalizeScore(score);
        responseDuration = normalizeResponseDuration(responseDuration);
        practicedAt = Objects.requireNonNull(practicedAt, "practicedAt must not be null");
    }

    public static PracticePerformance answered(
            boolean correct,
            PracticeFeedback feedback,
            BigDecimal score,
            Duration responseDuration,
            boolean hintUsed,
            Instant practicedAt
    ) {
        return new PracticePerformance(correct, feedback, score, responseDuration, hintUsed, practicedAt);
    }

    public static PracticePerformance binary(
            boolean correct,
            PracticeFeedback feedback,
            Duration responseDuration,
            boolean hintUsed,
            Instant practicedAt
    ) {
        return new PracticePerformance(
                correct,
                feedback,
                correct ? MAX_SCORE : MIN_SCORE,
                responseDuration,
                hintUsed,
                practicedAt
        );
    }

    public boolean recallFailed() {
        return !correct || feedback.recallFailed();
    }

    public boolean passed() {
        return correct && score.compareTo(BigDecimal.valueOf(60)) >= 0;
    }

    public long responseSeconds() {
        return responseDuration.toSeconds();
    }

    private static BigDecimal normalizeScore(BigDecimal score) {
        Objects.requireNonNull(score, "score must not be null");
        if (score.compareTo(MIN_SCORE) < 0 || score.compareTo(MAX_SCORE) > 0) {
            throw new IllegalArgumentException("score must be between 0 and 100");
        }
        return score.stripTrailingZeros();
    }

    private static Duration normalizeResponseDuration(Duration responseDuration) {
        Objects.requireNonNull(responseDuration, "responseDuration must not be null");
        if (responseDuration.isNegative()) {
            throw new IllegalArgumentException("responseDuration must not be negative");
        }
        return responseDuration;
    }
}
