package com.sherwinzeng.mementomed.education.infrastructure.persistence.session;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.sherwinzeng.mementomed.education.domain.session.BufferedStudyFeedback;
import com.sherwinzeng.mementomed.education.domain.session.StudyFeedbackBatch;
import com.sherwinzeng.mementomed.education.domain.session.StudyFeedbackBatchRepository;
import com.sherwinzeng.mementomed.education.domain.study.PracticeFeedback;

/**
 * MyBatis-Plus repository for persisted study feedback audit batches.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Repository
public class MyBatisStudyFeedbackBatchRepository implements StudyFeedbackBatchRepository {
    private final StudyFeedbackBatchMapper batchMapper;
    private final BufferedStudyFeedbackMapper attemptMapper;

    public MyBatisStudyFeedbackBatchRepository(
            StudyFeedbackBatchMapper batchMapper,
            BufferedStudyFeedbackMapper attemptMapper
    ) {
        this.batchMapper = Objects.requireNonNull(batchMapper, "batchMapper must not be null");
        this.attemptMapper = Objects.requireNonNull(attemptMapper, "attemptMapper must not be null");
    }

    @Override
    public Optional<StudyFeedbackBatch> findByIdAndLearnerId(String batchId, Long learnerId) {
        return Optional.ofNullable(batchMapper.selectOne(
                new LambdaQueryWrapper<StudyFeedbackBatchEntity>()
                        .eq(StudyFeedbackBatchEntity::getBatchId, batchId)
                        .eq(StudyFeedbackBatchEntity::getLearnerId, learnerId)
        )).map(this::toDomain);
    }

    @Override
    public Optional<StudyFeedbackBatch> findByIdForUpdate(String batchId) {
        return Optional.ofNullable(batchMapper.selectOne(
                new LambdaQueryWrapper<StudyFeedbackBatchEntity>()
                        .eq(StudyFeedbackBatchEntity::getBatchId, batchId)
                        .last("FOR UPDATE")
        )).map(this::toDomain);
    }

    @Override
    public List<String> findProcessedBefore(Instant processedBefore, int limit) {
        if (limit <= 0) {
            throw new IllegalArgumentException("limit must be positive");
        }
        return batchMapper.selectList(
                        new LambdaQueryWrapper<StudyFeedbackBatchEntity>()
                                .eq(StudyFeedbackBatchEntity::getStatus, StudyFeedbackBatch.Status.PROCESSED.name())
                                .lt(StudyFeedbackBatchEntity::getProcessedAt, processedBefore)
                                .orderByAsc(StudyFeedbackBatchEntity::getProcessedAt)
                                .last("LIMIT " + limit)
                ).stream()
                .map(StudyFeedbackBatchEntity::getBatchId)
                .toList();
    }

    @Override
    public StudyFeedbackBatch insertIfAbsent(StudyFeedbackBatch batch) {
        StudyFeedbackBatchEntity entity = toEntity(batch);
        int inserted = batchMapper.insertIfAbsent(entity);
        if (inserted == 1) {
            List<BufferedStudyFeedbackEntity> attempts = new java.util.ArrayList<>(batch.attempts().size());
            for (int position = 0; position < batch.attempts().size(); position++) {
                attempts.add(toEntity(batch.batchId(), position, batch.attempts().get(position)));
            }
            attemptMapper.insertBatch(attempts);
            return batch;
        }
        return toDomain(Objects.requireNonNull(
                batchMapper.selectById(batch.batchId()),
                "Concurrent feedback batch insert did not produce a persisted row"
        ));
    }

    @Override
    public StudyFeedbackBatch save(StudyFeedbackBatch batch) {
        StudyFeedbackBatchEntity entity = toEntity(batch);
        if (batchMapper.selectById(batch.batchId()) == null) {
            return insertIfAbsent(batch);
        }
        batchMapper.updateById(entity);
        return batch;
    }

    @Override
    public void deletePermanently(String batchId) {
        batchMapper.deleteById(batchId);
    }

    private StudyFeedbackBatch toDomain(StudyFeedbackBatchEntity entity) {
        List<BufferedStudyFeedback> attempts = attemptMapper.selectList(
                        new LambdaQueryWrapper<BufferedStudyFeedbackEntity>()
                                .eq(BufferedStudyFeedbackEntity::getBatchId, entity.getBatchId())
                                .orderByAsc(BufferedStudyFeedbackEntity::getAttemptPosition)
                ).stream()
                .map(row -> new BufferedStudyFeedback(
                        row.getAttemptId(),
                        row.getItemId(),
                        row.getPresentationNumber(),
                        PracticeFeedback.valueOf(row.getFeedbackCode()),
                        Duration.ofMillis(row.getResponseDurationMillis()),
                        Boolean.TRUE.equals(row.getHintUsed())
                ))
                .toList();
        return StudyFeedbackBatch.rehydrate(
                entity.getBatchId(),
                entity.getLearnerId(),
                entity.getSessionId(),
                entity.getRequestHash(),
                entity.getExpectedSessionVersion(),
                attempts,
                StudyFeedbackBatch.Status.valueOf(entity.getStatus()),
                entity.getRetryCount(),
                entity.getAcceptedCount(),
                entity.getDuplicateCount(),
                entity.getFailureReason(),
                entity.getReceivedAt(),
                entity.getNextAttemptAt(),
                entity.getProcessedAt()
        );
    }

    private StudyFeedbackBatchEntity toEntity(StudyFeedbackBatch batch) {
        StudyFeedbackBatchEntity entity = new StudyFeedbackBatchEntity();
        entity.setBatchId(batch.batchId());
        entity.setLearnerId(batch.learnerId());
        entity.setSessionId(batch.sessionId());
        entity.setRequestHash(batch.requestHash());
        entity.setExpectedSessionVersion(batch.expectedSessionVersion());
        entity.setStatus(batch.status().name());
        entity.setRetryCount(batch.retryCount());
        entity.setAttemptCount(batch.attempts().size());
        entity.setAcceptedCount(batch.acceptedCount());
        entity.setDuplicateCount(batch.duplicateCount());
        entity.setFailureReason(batch.failureReason());
        entity.setReceivedAt(batch.receivedAt());
        entity.setNextAttemptAt(batch.nextAttemptAt());
        entity.setProcessedAt(batch.processedAt());
        return entity;
    }

    private BufferedStudyFeedbackEntity toEntity(
            String batchId,
            int position,
            BufferedStudyFeedback attempt
    ) {
        BufferedStudyFeedbackEntity entity = new BufferedStudyFeedbackEntity();
        entity.setId(IdWorker.getId());
        entity.setBatchId(batchId);
        entity.setAttemptPosition(position);
        entity.setAttemptId(attempt.attemptId());
        entity.setItemId(attempt.itemId());
        entity.setPresentationNumber(attempt.presentationNumber());
        entity.setFeedbackCode(attempt.feedback().name());
        entity.setResponseDurationMillis(attempt.responseDuration().toMillis());
        entity.setHintUsed(attempt.hintUsed());
        return entity;
    }
}
