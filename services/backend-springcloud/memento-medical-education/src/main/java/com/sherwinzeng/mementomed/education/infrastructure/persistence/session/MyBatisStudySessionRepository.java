package com.sherwinzeng.mementomed.education.infrastructure.persistence.session;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sherwinzeng.mementomed.education.domain.session.DepartmentStudyHistory;
import com.sherwinzeng.mementomed.education.domain.session.StudySession;
import com.sherwinzeng.mementomed.education.domain.session.StudySessionItem;
import com.sherwinzeng.mementomed.education.domain.session.StudySessionRepository;
import com.sherwinzeng.mementomed.education.domain.study.PracticeFeedback;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalDepartment;

/**
 * MyBatis-Plus repository for daily study-session aggregates.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Repository
public class MyBatisStudySessionRepository implements StudySessionRepository {
    private final StudySessionMapper sessionMapper;
    private final StudySessionItemMapper itemMapper;

    public MyBatisStudySessionRepository(StudySessionMapper sessionMapper, StudySessionItemMapper itemMapper) {
        this.sessionMapper = Objects.requireNonNull(sessionMapper, "sessionMapper must not be null");
        this.itemMapper = Objects.requireNonNull(itemMapper, "itemMapper must not be null");
    }

    @Override
    public Optional<StudySession> findByLearnerIdAndStudyDate(Long learnerId, LocalDate studyDate) {
        LambdaQueryWrapper<StudySessionEntity> query = new LambdaQueryWrapper<StudySessionEntity>()
                .eq(StudySessionEntity::getLearnerId, learnerId)
                .eq(StudySessionEntity::getStudyDate, studyDate)
                .orderByDesc(StudySessionEntity::getSessionSequence)
                .last("LIMIT 1");
        return Optional.ofNullable(sessionMapper.selectOne(query)).map(this::toDomain);
    }

    @Override
    public Optional<StudySession> findBySessionIdAndLearnerId(String sessionId, Long learnerId) {
        LambdaQueryWrapper<StudySessionEntity> query = new LambdaQueryWrapper<StudySessionEntity>()
                .eq(StudySessionEntity::getSessionId, sessionId)
                .eq(StudySessionEntity::getLearnerId, learnerId);
        return Optional.ofNullable(sessionMapper.selectOne(query)).map(this::toDomain);
    }

    @Override
    public boolean existsBySessionIdAndLearnerId(String sessionId, Long learnerId) {
        return sessionMapper.selectCount(
                new LambdaQueryWrapper<StudySessionEntity>()
                        .eq(StudySessionEntity::getSessionId, sessionId)
                        .eq(StudySessionEntity::getLearnerId, learnerId)
        ) > 0;
    }

    @Override
    public Optional<StudySession> findBySessionIdAndLearnerIdForUpdate(String sessionId, Long learnerId) {
        LambdaQueryWrapper<StudySessionEntity> query = new LambdaQueryWrapper<StudySessionEntity>()
                .eq(StudySessionEntity::getSessionId, sessionId)
                .eq(StudySessionEntity::getLearnerId, learnerId)
                .last("FOR UPDATE");
        return Optional.ofNullable(sessionMapper.selectOne(query)).map(this::toDomain);
    }

    @Override
    public List<StudySessionItem> findItemsAfterPosition(String sessionId, int afterPosition, int limit) {
        return itemMapper.selectList(
                        new LambdaQueryWrapper<StudySessionItemEntity>()
                                .eq(StudySessionItemEntity::getSessionId, sessionId)
                                .gt(StudySessionItemEntity::getPosition, afterPosition)
                                .orderByAsc(StudySessionItemEntity::getPosition)
                                .last("LIMIT " + limit)
                ).stream()
                .map(this::toDomainItem)
                .toList();
    }

    @Override
    public Map<MedicalDepartment, DepartmentStudyHistory> findDepartmentHistory(
            Long learnerId,
            LocalDate sinceDate,
            LocalDate beforeDate
    ) {
        Map<MedicalDepartment, DepartmentStudyHistory> history = new EnumMap<>(MedicalDepartment.class);
        for (DepartmentStudyHistoryRow row : itemMapper.selectDepartmentHistory(
                learnerId,
                sinceDate,
                beforeDate
        )) {
            history.put(
                    MedicalDepartment.fromCode(row.getDepartmentCode()),
                    new DepartmentStudyHistory(row.getRecentSelectionCount(), row.getLastSelectedDate())
            );
        }
        return Map.copyOf(history);
    }

    @Override
    public StudySession save(StudySession session) {
        Objects.requireNonNull(session, "session must not be null");
        StudySessionEntity entity = toEntity(session);
        if (sessionMapper.selectById(session.sessionId()) == null) {
            sessionMapper.insert(entity);
        } else {
            sessionMapper.updateById(entity);
        }
        for (StudySessionItem item : session.items()) {
            StudySessionItemEntity itemEntity = toEntity(session.sessionId(), item);
            if (itemMapper.selectById(item.itemId()) == null) {
                itemMapper.insert(itemEntity);
            } else {
                itemMapper.updateById(itemEntity);
            }
        }
        return session;
    }

    private StudySession toDomain(StudySessionEntity entity) {
        List<StudySessionItem> items = itemMapper.selectList(
                        new LambdaQueryWrapper<StudySessionItemEntity>()
                                .eq(StudySessionItemEntity::getSessionId, entity.getSessionId())
                                .orderByAsc(StudySessionItemEntity::getPosition)
                ).stream()
                .map(this::toDomainItem)
                .toList();
        return StudySession.rehydrate(
                entity.getSessionId(),
                entity.getLearnerId(),
                entity.getStudyDate(),
                entity.getPlanVersion(),
                entity.getSessionSequence(),
                entity.getDailyNewWordTarget(),
                entity.getDueReviewCount(),
                entity.getReviewItemCount(),
                entity.getNewItemCount(),
                items,
                entity.getSessionVersion(),
                StudySession.Status.valueOf(entity.getStatus()),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getCompletedAt()
        );
    }

    private StudySessionItem toDomainItem(StudySessionItemEntity row) {
        return StudySessionItem.rehydrate(
                row.getItemId(),
                row.getPosition(),
                row.getTermId(),
                row.getContextId(),
                MedicalDepartment.fromCode(row.getDepartmentCode()),
                StudySessionItem.Source.valueOf(row.getItemSource()),
                StudySessionItem.Status.valueOf(row.getStatus()),
                row.getPresentationCount(),
                row.getLearningStep(),
                row.getAttemptId(),
                row.getFeedbackCode() == null ? null : PracticeFeedback.valueOf(row.getFeedbackCode()),
                row.getResponseDurationMillis(),
                row.getHintUsed(),
                row.getLastAnsweredAt(),
                row.getCompletedAt()
        );
    }

    private StudySessionEntity toEntity(StudySession session) {
        StudySessionEntity entity = new StudySessionEntity();
        entity.setSessionId(session.sessionId());
        entity.setLearnerId(session.learnerId());
        entity.setStudyDate(session.studyDate());
        entity.setPlanVersion(session.planVersion());
        entity.setSessionSequence(session.sessionSequence());
        entity.setSessionVersion(session.sessionVersion());
        entity.setStatus(session.status().name());
        entity.setDailyNewWordTarget(session.dailyNewWordTarget());
        entity.setDueReviewCount(session.dueReviewCount());
        entity.setReviewItemCount(session.reviewItemCount());
        entity.setNewItemCount(session.newItemCount());
        entity.setCreatedAt(session.createdAt());
        entity.setUpdatedAt(session.updatedAt());
        entity.setCompletedAt(session.completedAt());
        return entity;
    }

    private StudySessionItemEntity toEntity(String sessionId, StudySessionItem item) {
        StudySessionItemEntity entity = new StudySessionItemEntity();
        entity.setItemId(item.itemId());
        entity.setSessionId(sessionId);
        entity.setPosition(item.position());
        entity.setTermId(item.termId());
        entity.setContextId(item.contextId());
        entity.setDepartmentCode(item.department().code());
        entity.setItemSource(item.source().name());
        entity.setStatus(item.status().name());
        entity.setPresentationCount(item.presentationCount());
        entity.setLearningStep(item.learningStep());
        entity.setAttemptId(item.attemptId());
        entity.setFeedbackCode(item.feedback() == null ? null : item.feedback().name());
        entity.setResponseDurationMillis(item.responseDurationMillis());
        entity.setHintUsed(item.hintUsed());
        entity.setLastAnsweredAt(item.lastAnsweredAt());
        entity.setCompletedAt(item.completedAt());
        return entity;
    }
}
