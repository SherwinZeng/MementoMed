package com.sherwinzeng.mementomed.education.domain.memory.conversion;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

import org.springframework.stereotype.Component;

import com.google.gson.JsonObject;
import com.sherwinzeng.mementomed.education.domain.memory.ReviewSchedule;
import com.sherwinzeng.mementomed.education.domain.study.LearnerStudyProgress;
import com.sherwinzeng.mementomed.education.domain.study.PracticePerformance;

/**
 * Caps the first review intervals after an approximate memory-algorithm conversion.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Component
public class MemoryMigrationGuardPolicy {
    public ReviewSchedule apply(
            LearnerStudyProgress progress,
            PracticePerformance performance,
            ReviewSchedule proposedSchedule
    ) {
        Objects.requireNonNull(progress, "progress must not be null");
        Objects.requireNonNull(performance, "performance must not be null");
        Objects.requireNonNull(proposedSchedule, "proposedSchedule must not be null");

        JsonObject currentState = ConversionJsonSupport.tryReadObject(progress.algorithmStateJson());
        int reviewsRemaining = ConversionJsonSupport.readInt(
                currentState,
                ConversionJsonSupport.GUARD_REVIEWS_REMAINING,
                0
        );
        if (reviewsRemaining <= 0) {
            return proposedSchedule;
        }

        Duration maximumInterval = ConversionJsonSupport.readDuration(
                currentState,
                ConversionJsonSupport.GUARD_MAX_INTERVAL,
                Duration.ZERO
        );
        if (maximumInterval.isZero() || maximumInterval.isNegative()) {
            return proposedSchedule;
        }
        if (!proposedSchedule.nextReviewAt().isAfter(performance.practicedAt())) {
            return proposedSchedule;
        }
        Duration proposedInterval = Duration.between(performance.practicedAt(), proposedSchedule.nextReviewAt());
        Duration guardedInterval = proposedInterval.compareTo(maximumInterval) <= 0
                ? proposedInterval
                : maximumInterval;
        Instant guardedReviewAt = performance.practicedAt().plus(guardedInterval);
        String guardedStateJson = ConversionJsonSupport.carryMigrationGuard(
                proposedSchedule.algorithmStateJson(),
                currentState,
                reviewsRemaining - 1
        );
        return new ReviewSchedule(
                guardedReviewAt,
                proposedSchedule.masteryLevel(),
                proposedSchedule.memoryStrength(),
                guardedStateJson
        );
    }

}
