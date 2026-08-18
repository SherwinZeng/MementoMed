package com.sherwinzeng.mementomed.education.infrastructure.persistence.study;

import com.sherwinzeng.mementomed.education.domain.study.LearnerStudyProgress;
import com.sherwinzeng.mementomed.education.domain.study.StudyItemType;

/**
 * Converts learner study progress between the domain aggregate and persistence entity.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
final class LearnerStudyProgressPersistenceConverter {
    private static final int NOT_DELETED = 0;

    private LearnerStudyProgressPersistenceConverter() {
    }

    static LearnerStudyProgressEntity toEntity(LearnerStudyProgress progress) {
        LearnerStudyProgressEntity entity = new LearnerStudyProgressEntity();
        entity.setLearnerId(progress.learnerId());
        entity.setStudyItemId(progress.studyItemId());
        entity.setStudyItemType(progress.studyItemType().code());
        entity.setMemoryAlgorithmCode(progress.memoryAlgorithmCode());
        entity.setStatus(progress.status().name());
        entity.setNextReviewAt(progress.nextReviewAt());
        entity.setLastPracticedAt(progress.lastPracticedAt());
        entity.setPracticeCount(progress.practiceCount());
        entity.setLapseCount(progress.lapseCount());
        entity.setMasteryLevel(progress.masteryLevel());
        entity.setMemoryStrength(progress.memoryStrength());
        entity.setAlgorithmStateJson(progress.algorithmStateJson());
        entity.setDeleted(NOT_DELETED);
        return entity;
    }

    static LearnerStudyProgress toDomain(LearnerStudyProgressEntity entity) {
        return LearnerStudyProgress.rehydrate(
                entity.getLearnerId(),
                entity.getStudyItemId(),
                StudyItemType.fromCode(entity.getStudyItemType()),
                entity.getMemoryAlgorithmCode(),
                LearnerStudyProgress.Status.valueOf(entity.getStatus()),
                entity.getNextReviewAt(),
                entity.getLastPracticedAt(),
                entity.getPracticeCount(),
                entity.getLapseCount(),
                entity.getMasteryLevel(),
                entity.getMemoryStrength(),
                entity.getAlgorithmStateJson()
        );
    }
}
