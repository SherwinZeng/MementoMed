package com.sherwinzeng.mementomed.education.domain.study;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Repository contract for loading and saving learner progress on one medical study item.
 *
 * <p>The domain depends on this abstraction rather than MyBatis, JPA, or Redis details. Concrete
 * persistence implementations can be added in the infrastructure layer without changing memory
 * scheduling or practice workflow code.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface LearnerStudyProgressRepository {
    /**
     * Finds the learner's progress for a specific medical study item.
     *
     * @param learnerId learner identifier
     * @param studyItemId unified study item identifier
     * @param studyItemType medical study item type
     * @return existing learner progress when the item has been tracked
     */
    Optional<LearnerStudyProgress> findByLearnerIdAndStudyItem(
            Long learnerId,
            Long studyItemId,
            StudyItemType studyItemType
    );

    Optional<LearnerStudyProgress> findByLearnerIdAndStudyItemForUpdate(
            Long learnerId,
            Long studyItemId,
            StudyItemType studyItemType
    );

    /**
     * Persists the learner's progress after a practice attempt updates the review schedule.
     *
     * @param progress learner progress aggregate
     * @return saved learner progress aggregate
     */
    LearnerStudyProgress save(LearnerStudyProgress progress);

    List<LearnerStudyProgress> findDueVocabularyByLearnerId(Long learnerId, Instant dueAt, int limit);

    long countDueVocabularyByLearnerId(Long learnerId, Instant dueAt);

    List<LearnerStudyProgress> findAllByLearnerId(Long learnerId);

    List<LearnerStudyProgress> findAllByLearnerIdForUpdate(Long learnerId);
}
