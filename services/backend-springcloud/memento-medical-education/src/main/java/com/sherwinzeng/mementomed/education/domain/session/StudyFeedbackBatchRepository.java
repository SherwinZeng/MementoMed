package com.sherwinzeng.mementomed.education.domain.session;

import java.time.Instant;
import java.util.Optional;
import java.util.List;

/**
 * Repository contract for persisted feedback audit batches.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface StudyFeedbackBatchRepository {
    Optional<StudyFeedbackBatch> findByIdAndLearnerId(String batchId, Long learnerId);

    Optional<StudyFeedbackBatch> findByIdForUpdate(String batchId);

    List<String> findProcessedBefore(Instant processedBefore, int limit);

    StudyFeedbackBatch insertIfAbsent(StudyFeedbackBatch batch);

    StudyFeedbackBatch save(StudyFeedbackBatch batch);

    void deletePermanently(String batchId);
}
