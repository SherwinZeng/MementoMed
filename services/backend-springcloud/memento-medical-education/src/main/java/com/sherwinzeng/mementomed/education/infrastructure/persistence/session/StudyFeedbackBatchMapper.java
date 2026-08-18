package com.sherwinzeng.mementomed.education.infrastructure.persistence.session;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Insert;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * MyBatis mapper for persisted feedback audit batches.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Mapper
public interface StudyFeedbackBatchMapper extends BaseMapper<StudyFeedbackBatchEntity> {
    @Insert("""
            INSERT INTO edu_study_feedback_batch (
                batch_id, learner_id, session_id, request_hash, expected_session_version,
                status, retry_count, attempt_count, accepted_count, duplicate_count,
                failure_reason, received_at, next_attempt_at, processed_at
            ) VALUES (
                #{batchId}, #{learnerId}, #{sessionId}, #{requestHash}, #{expectedSessionVersion},
                #{status}, #{retryCount}, #{attemptCount}, #{acceptedCount}, #{duplicateCount},
                #{failureReason}, #{receivedAt}, #{nextAttemptAt}, #{processedAt}
            ) ON DUPLICATE KEY UPDATE batch_id = batch_id
            """)
    int insertIfAbsent(StudyFeedbackBatchEntity entity);
}
