package com.sherwinzeng.mementomed.education.domain.study;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

/**
 * Immutable value object describing one practice result for a medical learning item.
 *
 * <p>The same performance model supports different item types: a vocabulary card may use binary
 * correctness, a clinical case question may use partial scoring, and a drug calculation may use a
 * tolerance-based score. The value object keeps only algorithm-relevant facts and avoids depending
 * on any concrete content model.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param correct whether the learner's final answer is accepted as correct
 * @param feedback learner's subjective recall or solving difficulty
 * @param score normalized score in the range [0, 100]
 * @param responseDuration time spent before submitting the answer
 * @param hintUsed whether a hint, explanation, or formula reminder was used
 * @param practicedAt time when the practice attempt was completed
 */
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

    /**
     * Creates a performance result with an explicit normalized score.
     *
     * <p>Use this factory for clinical cases and drug calculation exercises where partial credit
     * or numeric tolerance may affect the final score.</p>
     *
     * @param correct whether the answer is accepted as correct
     * @param feedback learner's subjective feedback
     * @param score normalized score in the range [0, 100]
     * @param responseDuration time spent on the item
     * @param hintUsed whether any learning assistance was used
     * @param practicedAt completion time
     * @return immutable practice performance
     */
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

    /**
     * Creates a binary performance result for card-style recall.
     *
     * <p>Use this factory for vocabulary or formula cards when the item is either remembered or
     * forgotten and no partial score is needed.</p>
     *
     * @param correct whether the learner recalled the item correctly
     * @param feedback learner's subjective feedback
     * @param responseDuration time spent on the item
     * @param hintUsed whether any learning assistance was used
     * @param practicedAt completion time
     * @return immutable practice performance
     */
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

    /**
     * Determines whether this attempt should be treated as a memory lapse.
     *
     * @return true when the answer is incorrect or the learner explicitly selected AGAIN
     */
    public boolean recallFailed() {
        return !correct || feedback.recallFailed();
    }

    /**
     * Checks whether the result passes the default training threshold.
     *
     * <p>The threshold is intentionally conservative for early medical education workflows. A
     * future grading policy can replace this method when different departments or question types
     * need specialized pass criteria.</p>
     *
     * @return true when the answer is correct and the score is at least 60
     */
    public boolean passed() {
        return correct && score.compareTo(BigDecimal.valueOf(60)) >= 0;
    }

    /**
     * Returns the response duration in whole seconds for scheduling and analytics.
     *
     * @return response duration converted to seconds
     */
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
