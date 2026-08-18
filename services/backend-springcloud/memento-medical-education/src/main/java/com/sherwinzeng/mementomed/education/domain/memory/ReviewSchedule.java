package com.sherwinzeng.mementomed.education.domain.memory;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

import com.sherwinzeng.mementomed.education.domain.study.LearnerStudyProgress;
import com.sherwinzeng.mementomed.education.domain.study.PracticePerformance;

/**
 * Scheduling result returned by a memory algorithm after one medical practice attempt.
 *
 * <p>The schedule is intentionally algorithm-neutral. Ebbinghaus, SM-2, and future algorithms
 * return the same common fields, while their private state is stored in {@code algorithmStateJson}.
 * The caller can then apply this result to {@link LearnerStudyProgress}.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param nextReviewAt next time when the learner should review this item
 * @param masteryLevel normalized mastery ratio in [0, 1]
 * @param memoryStrength normalized memory strength ratio in [0, 1]
 * @param algorithmStateJson algorithm-specific state snapshot encoded as JSON
 */
public record ReviewSchedule(
        Instant nextReviewAt,
        BigDecimal masteryLevel,
        BigDecimal memoryStrength,
        String algorithmStateJson
) {
    public ReviewSchedule {
        nextReviewAt = Objects.requireNonNull(nextReviewAt, "nextReviewAt must not be null");
        masteryLevel = MemoryScheduleSupport.requireRatio(masteryLevel, "masteryLevel");
        memoryStrength = MemoryScheduleSupport.requireRatio(memoryStrength, "memoryStrength");
        algorithmStateJson = MemoryScheduleSupport.normalizeStateJson(algorithmStateJson);
    }

    /**
     * Applies this schedule to the learner's progress aggregate.
     *
     * @param progress learner progress to update
     * @param performance practice performance that triggered this schedule
     */
    public void applyTo(LearnerStudyProgress progress, PracticePerformance performance) {
        Objects.requireNonNull(progress, "progress must not be null");
        progress.applyPracticeResult(
                performance,
                nextReviewAt,
                masteryLevel,
                memoryStrength,
                algorithmStateJson
        );
    }
}
