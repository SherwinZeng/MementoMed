package com.sherwinzeng.mementomed.workflow.infrastructure.persistence.speech;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechGenerationTask;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechGenerationTaskRepository;

/**
 * MyBatis repository for immutable generation snapshots and mutable task state.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Repository
public class MyBatisSpeechGenerationTaskRepository implements SpeechGenerationTaskRepository {
    private static final int INSERT_BATCH_SIZE = 200;

    private final SpeechGenerationTaskMapper mapper;

    @Autowired
    public MyBatisSpeechGenerationTaskRepository(SpeechGenerationTaskMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public void insertAll(Collection<SpeechGenerationTask> tasks) {
        List<SpeechGenerationTaskEntity> entities = tasks.stream()
                .map(SpeechPersistenceConverter::toEntity)
                .toList();
        for (int from = 0; from < entities.size(); from += INSERT_BATCH_SIZE) {
            List<SpeechGenerationTaskEntity> batch = entities.subList(
                    from, Math.min(from + INSERT_BATCH_SIZE, entities.size()));
            if (mapper.insertBatch(batch) != batch.size()) {
                throw new IllegalStateException("Failed to insert all speech generation tasks");
            }
        }
    }

    @Override
    public Optional<SpeechGenerationTask> findById(String taskId) {
        return Optional.ofNullable(mapper.selectById(taskId)).map(SpeechPersistenceConverter::toDomain);
    }

    @Override
    public Optional<SpeechGenerationTask> findByIdForUpdate(String taskId) {
        return Optional.ofNullable(mapper.selectByIdForUpdate(taskId))
                .map(SpeechPersistenceConverter::toDomain);
    }

    @Override
    public void update(SpeechGenerationTask task) {
        if (mapper.updateById(SpeechPersistenceConverter.toEntity(task)) != 1) {
            throw new IllegalStateException("Failed to update speech generation task: " + task.taskId());
        }
    }

    @Override
    public int cancelIncompleteByReleaseId(String releaseId, Instant cancelledAt) {
        return mapper.cancelIncompleteByReleaseId(releaseId, cancelledAt);
    }
}
