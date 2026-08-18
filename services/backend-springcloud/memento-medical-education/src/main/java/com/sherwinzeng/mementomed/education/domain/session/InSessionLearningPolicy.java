package com.sherwinzeng.mementomed.education.domain.session;

import java.util.Objects;

import org.springframework.stereotype.Component;

import com.sherwinzeng.mementomed.education.domain.study.PracticeFeedback;

/**
 * Controls learning steps and deterministic card spacing inside one study session.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Component
public final class InSessionLearningPolicy {
    public static final int NEW_CARD_REQUIRED_STEPS = 4;
    public static final int REVIEW_RELEARNING_REQUIRED_STEPS = 2;

    public Decision decide(
            StudySessionItem.Source source,
            StudySessionItem.Status status,
            int currentLearningStep,
            int presentationNumber,
            int activePoolSize,
            String itemId,
            PracticeFeedback feedback
    ) {
        Objects.requireNonNull(source, "source must not be null");
        Objects.requireNonNull(status, "status must not be null");
        Objects.requireNonNull(feedback, "feedback must not be null");
        if (currentLearningStep < 0 || presentationNumber <= 0 || activePoolSize <= 0) {
            throw new IllegalArgumentException("Learning state values must be positive or zero");
        }

        boolean firstReview = source == StudySessionItem.Source.REVIEW
                && status == StudySessionItem.Status.PENDING
                && presentationNumber == 1;
        if (firstReview && feedback == PracticeFeedback.GOOD) {
            return new Decision(currentLearningStep, true, 0, 1);
        }

        int nextStep = switch (feedback) {
            case GOOD -> currentLearningStep + 1;
            case HARD -> currentLearningStep;
            case AGAIN -> 0;
        };
        int requiredSteps = source == StudySessionItem.Source.NEW
                ? NEW_CARD_REQUIRED_STEPS
                : REVIEW_RELEARNING_REQUIRED_STEPS;
        boolean graduated = nextStep >= requiredSteps;
        int reinsertAfterCards = graduated
                ? 0
                : deterministicGap(itemId, presentationNumber, nextStep, activePoolSize, feedback);
        return new Decision(nextStep, graduated, reinsertAfterCards, requiredSteps);
    }

    private int deterministicGap(
            String itemId,
            int presentationNumber,
            int learningStep,
            int activePoolSize,
            PracticeFeedback feedback
    ) {
        int lowerBound;
        int upperBound;
        switch (feedback) {
            case AGAIN -> {
                lowerBound = Math.max(5, rounded(activePoolSize, 0.10));
                upperBound = Math.max(lowerBound, rounded(activePoolSize, 0.20));
            }
            case HARD -> {
                lowerBound = Math.max(10, rounded(activePoolSize, 0.24));
                upperBound = Math.max(lowerBound, rounded(activePoolSize, 0.40));
            }
            case GOOD -> {
                double lowerRatio = Math.min(0.70, 0.40 + (learningStep * 0.10));
                double upperRatio = Math.min(1.00, lowerRatio + 0.20);
                lowerBound = Math.max(20, rounded(activePoolSize, lowerRatio));
                upperBound = Math.max(lowerBound, rounded(activePoolSize, upperRatio));
            }
            default -> throw new IllegalStateException("Unsupported feedback: " + feedback);
        }
        int hash = stableHash(itemId, presentationNumber, learningStep);
        return lowerBound + Math.floorMod(hash, upperBound - lowerBound + 1);
    }

    private int rounded(int value, double ratio) {
        return (int) Math.round(value * ratio);
    }

    private int stableHash(String itemId, int presentationNumber, int learningStep) {
        String normalizedItemId = Objects.requireNonNull(itemId, "itemId must not be null");
        int hash = 0x811c9dc5;
        for (int index = 0; index < normalizedItemId.length(); index++) {
            hash ^= normalizedItemId.charAt(index);
            hash *= 0x01000193;
        }
        hash ^= presentationNumber * 0x45d9f3b;
        hash ^= learningStep * 0x119de1f3;
        return hash;
    }

    public record Decision(
            int learningStep,
            boolean graduated,
            int reinsertAfterCards,
            int requiredLearningSteps
    ) {
        public Decision {
            if (learningStep < 0 || reinsertAfterCards < 0 || requiredLearningSteps <= 0) {
                throw new IllegalArgumentException("Learning decision values are invalid");
            }
        }
    }
}
