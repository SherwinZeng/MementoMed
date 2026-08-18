package com.sherwinzeng.mementomed.education.infrastructure.persistence.study;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sherwinzeng.mementomed.education.domain.study.LearnerStudyProgress;
import com.sherwinzeng.mementomed.education.domain.study.LearnerStudyProgressRepository;
import com.sherwinzeng.mementomed.education.domain.study.StudyItemType;

/**
 * MyBatis-Plus implementation of learner study progress persistence.
 *
 * <p>The repository translates between persistence rows and the domain aggregate, keeping SQL and
 * MyBatis details out of the medical study workflow.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Repository
public class MyBatisLearnerStudyProgressRepository implements LearnerStudyProgressRepository {
    private final LearnerStudyProgressMapper progressMapper;

    @Autowired
    public MyBatisLearnerStudyProgressRepository(LearnerStudyProgressMapper progressMapper) {
        this.progressMapper = Objects.requireNonNull(progressMapper, "progressMapper must not be null");
    }

    @Override
    public Optional<LearnerStudyProgress> findByLearnerIdAndStudyItem(
            Long learnerId,
            Long studyItemId,
            StudyItemType studyItemType
    ) {
        return Optional.ofNullable(selectByBusinessKey(learnerId, studyItemId, studyItemType))
                .map(LearnerStudyProgressPersistenceConverter::toDomain);
    }

    @Override
    public Optional<LearnerStudyProgress> findByLearnerIdAndStudyItemForUpdate(
            Long learnerId,
            Long studyItemId,
            StudyItemType studyItemType
    ) {
        return Optional.ofNullable(selectByBusinessKey(learnerId, studyItemId, studyItemType, true))
                .map(LearnerStudyProgressPersistenceConverter::toDomain);
    }

    @Override
    public LearnerStudyProgress save(LearnerStudyProgress progress) {
        Objects.requireNonNull(progress, "progress must not be null");

        LearnerStudyProgressEntity entity = LearnerStudyProgressPersistenceConverter.toEntity(progress);
        LearnerStudyProgressEntity existingEntity = selectByBusinessKey(
                progress.learnerId(),
                progress.studyItemId(),
                progress.studyItemType()
        );
        Instant now = Instant.now();

        if (existingEntity == null) {
            entity.setCreatedAt(now);
            entity.setUpdatedAt(now);
            progressMapper.insert(entity);
            return progress;
        }

        entity.setId(existingEntity.getId());
        entity.setCreatedAt(existingEntity.getCreatedAt());
        entity.setUpdatedAt(now);
        progressMapper.updateById(entity);
        return progress;
    }

    @Override
    public List<LearnerStudyProgress> findDueVocabularyByLearnerId(Long learnerId, Instant dueAt, int limit) {
        Objects.requireNonNull(learnerId, "learnerId must not be null");
        Objects.requireNonNull(dueAt, "dueAt must not be null");
        if (limit <= 0) {
            throw new IllegalArgumentException("limit must be positive");
        }
        LambdaQueryWrapper<LearnerStudyProgressEntity> query = dueVocabularyQuery(learnerId, dueAt)
                .orderByAsc(LearnerStudyProgressEntity::getNextReviewAt)
                .orderByAsc(LearnerStudyProgressEntity::getStudyItemId)
                .last("LIMIT " + limit);
        return progressMapper.selectList(query).stream()
                .map(LearnerStudyProgressPersistenceConverter::toDomain)
                .toList();
    }

    @Override
    public long countDueVocabularyByLearnerId(Long learnerId, Instant dueAt) {
        Objects.requireNonNull(learnerId, "learnerId must not be null");
        Objects.requireNonNull(dueAt, "dueAt must not be null");
        return progressMapper.selectCount(dueVocabularyQuery(learnerId, dueAt));
    }

    @Override
    public List<LearnerStudyProgress> findAllByLearnerId(Long learnerId) {
        Objects.requireNonNull(learnerId, "learnerId must not be null");
        return progressMapper.selectList(
                        new LambdaQueryWrapper<LearnerStudyProgressEntity>()
                                .eq(LearnerStudyProgressEntity::getLearnerId, learnerId)
                                .orderByAsc(LearnerStudyProgressEntity::getStudyItemType)
                                .orderByAsc(LearnerStudyProgressEntity::getStudyItemId)
                ).stream()
                .map(LearnerStudyProgressPersistenceConverter::toDomain)
                .toList();
    }

    @Override
    public List<LearnerStudyProgress> findAllByLearnerIdForUpdate(Long learnerId) {
        Objects.requireNonNull(learnerId, "learnerId must not be null");
        return progressMapper.selectList(
                        new LambdaQueryWrapper<LearnerStudyProgressEntity>()
                                .eq(LearnerStudyProgressEntity::getLearnerId, learnerId)
                                .orderByAsc(LearnerStudyProgressEntity::getStudyItemType)
                                .orderByAsc(LearnerStudyProgressEntity::getStudyItemId)
                                .last("FOR UPDATE")
                ).stream()
                .map(LearnerStudyProgressPersistenceConverter::toDomain)
                .toList();
    }

    private LambdaQueryWrapper<LearnerStudyProgressEntity> dueVocabularyQuery(Long learnerId, Instant dueAt) {
        return new LambdaQueryWrapper<LearnerStudyProgressEntity>()
                .eq(LearnerStudyProgressEntity::getLearnerId, learnerId)
                .eq(LearnerStudyProgressEntity::getStudyItemType, StudyItemType.VOCABULARY_CARD.code())
                .gt(LearnerStudyProgressEntity::getPracticeCount, 0)
                .ne(LearnerStudyProgressEntity::getStatus, LearnerStudyProgress.Status.SUSPENDED.name())
                .le(LearnerStudyProgressEntity::getNextReviewAt, dueAt);
    }

    private LearnerStudyProgressEntity selectByBusinessKey(
            Long learnerId,
            Long studyItemId,
            StudyItemType studyItemType
    ) {
        return selectByBusinessKey(learnerId, studyItemId, studyItemType, false);
    }

    private LearnerStudyProgressEntity selectByBusinessKey(
            Long learnerId,
            Long studyItemId,
            StudyItemType studyItemType,
            boolean forUpdate
    ) {
        Objects.requireNonNull(learnerId, "learnerId must not be null");
        Objects.requireNonNull(studyItemId, "studyItemId must not be null");
        Objects.requireNonNull(studyItemType, "studyItemType must not be null");

        LambdaQueryWrapper<LearnerStudyProgressEntity> queryWrapper =
                new LambdaQueryWrapper<LearnerStudyProgressEntity>()
                        .eq(LearnerStudyProgressEntity::getLearnerId, learnerId)
                        .eq(LearnerStudyProgressEntity::getStudyItemId, studyItemId)
                        .eq(LearnerStudyProgressEntity::getStudyItemType, studyItemType.code());
        if (forUpdate) {
            queryWrapper.last("FOR UPDATE");
        }
        return progressMapper.selectOne(queryWrapper);
    }
}
