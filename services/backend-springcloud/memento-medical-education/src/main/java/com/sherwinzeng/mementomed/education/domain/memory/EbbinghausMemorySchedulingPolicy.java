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
 * Ebbinghaus-inspired staged review policy for medical study items.
 *
 * <p>The policy is useful for early-stage medical vocabulary, formula, and calculation drills
 * because it creates short initial review intervals and gradually expands them after successful
 * recall. The stage is persisted in algorithm state JSON and is independent from content type.</p>
 *
 * @author sherwinzeng <zengxiangruiit@gmail.com>
 */
@Component
public class EbbinghausMemorySchedulingPolicy implements MemorySchedulingPolicy {
    private static final String STATE_ALGORITHM = "algorithm";
    private static final String STATE_STAGE = "stage";
    private static final String STATE_REVIEW_INTERVAL = "reviewInterval";
    private static final String STATE_LAST_FEEDBACK = "lastFeedback";

    private static final Duration FAILED_REVIEW_INTERVAL = Duration.ofMinutes(5);
    private static final Duration[] REVIEW_INTERVALS = {
            Duration.ofMinutes(20),
            Duration.ofHours(1),
            Duration.ofHours(8),
            Duration.ofDays(1),
            Duration.ofDays(2),
            Duration.ofDays(4),
            Duration.ofDays(7),
            Duration.ofDays(15),
            Duration.ofDays(30)
    };

    @Override
    public MemoryAlgorithmCode algorithmCode() {
        return MemoryAlgorithmCode.EBBINGHAUS;
    }

    @Override
    public ReviewSchedule schedule(LearnerStudyProgress progress, PracticePerformance performance) {
        validateScheduleRequest(progress, performance);

        JsonObject state = MemoryScheduleSupport.readStateObject(progress.algorithmStateJson());
        int currentStage = MemoryScheduleSupport.readInt(state, STATE_STAGE, -1);
        int nextStage = resolveNextStage(currentStage, performance);
        Duration interval = performance.recallFailed() ? FAILED_REVIEW_INTERVAL : REVIEW_INTERVALS[nextStage];
        Instant nextReviewAt = performance.practicedAt().plus(interval);

        BigDecimal masteryLevel = calculateMasteryLevel(progress.masteryLevel(), performance);
        BigDecimal memoryStrength = calculateMemoryStrength(nextStage, performance);
        String algorithmStateJson = buildStateJson(nextStage, interval, performance.feedback());

        return new ReviewSchedule(nextReviewAt, masteryLevel, memoryStrength, algorithmStateJson);
    }

    private int resolveNextStage(int currentStage, PracticePerformance performance) {
        if (performance.recallFailed()) {
            return Math.max(0, currentStage - 1);
        }
        int stageStep = performance.feedback() == PracticeFeedback.EASY ? 2 : 1;
        if (performance.feedback() == PracticeFeedback.HARD) {
            stageStep = 0;
        }
        int nextStage = currentStage + stageStep;
        return Math.min(Math.max(0, nextStage), REVIEW_INTERVALS.length - 1);
    }

    private BigDecimal calculateMasteryLevel(BigDecimal currentMastery, PracticePerformance performance) {
        double delta = switch (performance.feedback()) {
            case AGAIN -> -0.20;
            case HARD -> 0.05;
            case GOOD -> 0.12;
            case EASY -> 0.20;
        };
        if (!performance.correct()) {
            delta = -0.20;
        }
        if (performance.hintUsed() && delta > 0) {
            delta -= 0.03;
        }
        return MemoryScheduleSupport.adjustRatio(currentMastery, delta);
    }

    private BigDecimal calculateMemoryStrength(int nextStage, PracticePerformance performance) {
        if (performance.recallFailed()) {
            return BigDecimal.valueOf(0.05);
        }
        double stageWeight = (double) nextStage / (REVIEW_INTERVALS.length - 1);
        double feedbackBonus = switch (performance.feedback()) {
            case AGAIN -> 0.00;
            case HARD -> 0.05;
            case GOOD -> 0.10;
            case EASY -> 0.16;
        };
        return MemoryScheduleSupport.toRatio(stageWeight + feedbackBonus);
    }

    private String buildStateJson(int nextStage, Duration interval, PracticeFeedback feedback) {
        JsonObject state = new JsonObject();
        state.addProperty(STATE_ALGORITHM, algorithmCode().code());
        state.addProperty(STATE_STAGE, nextStage);
        state.addProperty(STATE_REVIEW_INTERVAL, interval.toString());
        state.addProperty(STATE_LAST_FEEDBACK, feedback.name());
        return MemoryScheduleSupport.writeStateObject(state);
    }
}
