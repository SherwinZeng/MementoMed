package com.sherwinzeng.mementomed.education.domain.memory;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;

import org.springframework.stereotype.Component;

import com.google.gson.JsonObject;
import com.sherwinzeng.mementomed.education.domain.study.LearnerStudyProgress;
import com.sherwinzeng.mementomed.education.domain.study.PracticeFeedback;
import com.sherwinzeng.mementomed.education.domain.study.PracticePerformance;

/**
 * SM-2 spaced repetition policy adapted for medical education practice.
 *
 * <p>The original SM-2 model uses a quality score from 0 to 5. This policy maps the platform's
 * four feedback values to that quality scale, keeps ease factor and repetition count in algorithm
 * state JSON, and returns common progress fields for the learning aggregate.</p>
 *
 * @author sherwinzeng <zengxiangruiit@gmail.com>
 */
@Component
public class Sm2MemorySchedulingPolicy implements MemorySchedulingPolicy {
    private static final String STATE_ALGORITHM = "algorithm";
    private static final String STATE_EASE_FACTOR = "easeFactor";
    private static final String STATE_REPETITION = "repetition";
    private static final String STATE_INTERVAL_DAYS = "intervalDays";
    private static final String STATE_LAST_QUALITY = "lastQuality";

    private static final double DEFAULT_EASE_FACTOR = 2.5;
    private static final double MIN_EASE_FACTOR = 1.3;
    private static final Duration FAILED_REVIEW_INTERVAL = Duration.ofMinutes(10);

    @Override
    public MemoryAlgorithmCode algorithmCode() {
        return MemoryAlgorithmCode.SM2;
    }

    @Override
    public ReviewSchedule schedule(LearnerStudyProgress progress, PracticePerformance performance) {
        validateScheduleRequest(progress, performance);

        JsonObject state = MemoryScheduleSupport.readStateObject(progress.algorithmStateJson());
        double currentEaseFactor = MemoryScheduleSupport.readDouble(
                state,
                STATE_EASE_FACTOR,
                DEFAULT_EASE_FACTOR
        );
        int currentRepetition = MemoryScheduleSupport.readInt(state, STATE_REPETITION, 0);
        int currentIntervalDays = MemoryScheduleSupport.readInt(state, STATE_INTERVAL_DAYS, 0);

        int quality = mapToSm2Quality(performance);
        double nextEaseFactor = calculateEaseFactor(currentEaseFactor, quality);
        Sm2Interval nextInterval = calculateInterval(currentRepetition, currentIntervalDays, nextEaseFactor, quality);
        Instant nextReviewAt = performance.practicedAt().plus(nextInterval.duration());

        BigDecimal masteryLevel = calculateMasteryLevel(progress.masteryLevel(), performance);
        BigDecimal memoryStrength = calculateMemoryStrength(nextInterval.intervalDays(), nextEaseFactor, quality);
        String algorithmStateJson = buildStateJson(
                nextEaseFactor,
                nextInterval.repetition(),
                nextInterval.intervalDays(),
                quality
        );

        return new ReviewSchedule(nextReviewAt, masteryLevel, memoryStrength, algorithmStateJson);
    }

    private int mapToSm2Quality(PracticePerformance performance) {
        if (performance.recallFailed()) {
            return 2;
        }
        return switch (performance.feedback()) {
            case AGAIN -> 2;
            case HARD -> 3;
            case GOOD -> 4;
            case EASY -> 5;
        };
    }

    private double calculateEaseFactor(double currentEaseFactor, int quality) {
        double nextEaseFactor = currentEaseFactor
                + (0.1 - (5 - quality) * (0.08 + (5 - quality) * 0.02));
        return Math.max(MIN_EASE_FACTOR, nextEaseFactor);
    }

    private Sm2Interval calculateInterval(
            int currentRepetition,
            int currentIntervalDays,
            double easeFactor,
            int quality
    ) {
        if (quality < 3) {
            return new Sm2Interval(0, 0, FAILED_REVIEW_INTERVAL);
        }
        int nextRepetition = currentRepetition + 1;
        int nextIntervalDays;
        if (nextRepetition == 1) {
            nextIntervalDays = quality == 5 ? 2 : 1;
        } else if (nextRepetition == 2) {
            nextIntervalDays = quality == 3 ? 3 : 6;
        } else {
            nextIntervalDays = Math.max(1, (int) Math.round(Math.max(1, currentIntervalDays) * easeFactor));
        }
        return new Sm2Interval(nextRepetition, nextIntervalDays, Duration.ofDays(nextIntervalDays));
    }

    private BigDecimal calculateMasteryLevel(BigDecimal currentMastery, PracticePerformance performance) {
        double delta = switch (performance.feedback()) {
            case AGAIN -> -0.25;
            case HARD -> 0.07;
            case GOOD -> 0.15;
            case EASY -> 0.22;
        };
        if (!performance.correct()) {
            delta = -0.25;
        }
        if (performance.hintUsed() && delta > 0) {
            delta -= 0.04;
        }
        return MemoryScheduleSupport.adjustRatio(currentMastery, delta);
    }

    private BigDecimal calculateMemoryStrength(int intervalDays, double easeFactor, int quality) {
        if (quality < 3) {
            return BigDecimal.valueOf(0.05);
        }
        double intervalWeight = Math.min(1.0, intervalDays / 30.0);
        double easeWeight = Math.min(1.0, (easeFactor - MIN_EASE_FACTOR) / 2.0);
        return MemoryScheduleSupport.toRatio(intervalWeight * 0.7 + easeWeight * 0.3);
    }

    private String buildStateJson(double easeFactor, int repetition, int intervalDays, int quality) {
        JsonObject state = new JsonObject();
        state.addProperty(STATE_ALGORITHM, algorithmCode().code());
        state.addProperty(STATE_EASE_FACTOR, MemoryScheduleSupport.round(easeFactor));
        state.addProperty(STATE_REPETITION, repetition);
        state.addProperty(STATE_INTERVAL_DAYS, intervalDays);
        state.addProperty(STATE_LAST_QUALITY, quality);
        return MemoryScheduleSupport.writeStateObject(state);
    }

    private record Sm2Interval(int repetition, int intervalDays, Duration duration) {
    }
}
