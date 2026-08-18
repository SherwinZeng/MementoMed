package com.sherwinzeng.mementomed.education.infrastructure.persistence.session;

import java.time.Instant;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * MyBatis-Plus entity for one persisted feedback audit batch.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@TableName("edu_study_feedback_batch")
public class StudyFeedbackBatchEntity {
    @TableId(value = "batch_id", type = IdType.INPUT) private String batchId;
    @TableField("learner_id") private Long learnerId;
    @TableField("session_id") private String sessionId;
    @TableField("request_hash") private String requestHash;
    @TableField("expected_session_version") private Long expectedSessionVersion;
    @TableField("status") private String status;
    @TableField("retry_count") private Integer retryCount;
    @TableField("attempt_count") private Integer attemptCount;
    @TableField("accepted_count") private Integer acceptedCount;
    @TableField("duplicate_count") private Integer duplicateCount;
    @TableField("failure_reason") private String failureReason;
    @TableField("received_at") private Instant receivedAt;
    @TableField("next_attempt_at") private Instant nextAttemptAt;
    @TableField("processed_at") private Instant processedAt;
}
