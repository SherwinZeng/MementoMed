package com.sherwinzeng.mementomed.education.domain.plan;

import java.util.Optional;

/**
 * Repository contract for learner study-plan aggregates.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface LearnerStudyPlanRepository {
    Optional<LearnerStudyPlan> findByLearnerId(Long learnerId);

    Optional<LearnerStudyPlan> findByLearnerIdForUpdate(Long learnerId);

    LearnerStudyPlan save(LearnerStudyPlan studyPlan);
}
