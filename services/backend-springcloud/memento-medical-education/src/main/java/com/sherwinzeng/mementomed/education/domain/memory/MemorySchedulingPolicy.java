package com.sherwinzeng.mementomed.education.domain.memory;

import java.util.Objects;

import com.sherwinzeng.mementomed.education.domain.study.LearnerStudyProgress;
import com.sherwinzeng.mementomed.education.domain.study.PracticePerformance;

/**
 * Strategy interface for calculating the next review schedule of a medical study item.
 *
 * <p>Policies must be deterministic for the same progress and practice input. They may use
 * algorithm-specific JSON state from {@link LearnerStudyProgress#algorithmStateJson()}, but they
 * must return normalized common fields through {@link ReviewSchedule}.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface MemorySchedulingPolicy {
    /**
     * Returns the algorithm code handled by this policy.
     *
     * @return memory algorithm code
     */
    MemoryAlgorithmCode algorithmCode();

    /**
     * Calculates the next review schedule for one practice attempt.
     *
     * @param progress current learner progress
     * @param performance latest practice performance
     * @return next review schedule
     */
    ReviewSchedule schedule(LearnerStudyProgress progress, PracticePerformance performance);

    /**
     * Validates common policy input and prevents applying the wrong algorithm to a progress record.
     *
     * @param progress current learner progress
     * @param performance latest practice performance
     */
    default void validateScheduleRequest(LearnerStudyProgress progress, PracticePerformance performance) {
        Objects.requireNonNull(progress, "progress must not be null");
        Objects.requireNonNull(performance, "performance must not be null");
        if (!algorithmCode().code().equals(progress.memoryAlgorithmCode())) {
            throw new IllegalArgumentException(
                    "Progress algorithm code does not match policy: " + progress.memoryAlgorithmCode()
            );
        }
    }
}
