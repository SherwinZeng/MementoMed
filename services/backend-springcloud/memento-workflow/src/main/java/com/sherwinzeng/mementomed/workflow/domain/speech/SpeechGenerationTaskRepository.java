package com.sherwinzeng.mementomed.workflow.domain.speech;

import java.time.Instant;
import java.util.Collection;
import java.util.Optional;

/**
 * Repository for canonical-term speech generation task entities.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface SpeechGenerationTaskRepository {
    void insertAll(Collection<SpeechGenerationTask> tasks);

    Optional<SpeechGenerationTask> findById(String taskId);

    Optional<SpeechGenerationTask> findByIdForUpdate(String taskId);

    void update(SpeechGenerationTask task);

    int cancelIncompleteByReleaseId(String releaseId, Instant cancelledAt);
}
