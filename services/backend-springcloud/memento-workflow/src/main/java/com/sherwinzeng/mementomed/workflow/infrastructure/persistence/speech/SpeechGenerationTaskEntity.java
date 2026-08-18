package com.sherwinzeng.mementomed.workflow.infrastructure.persistence.speech;

import java.time.Instant;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * Persistence entity for one canonical-term speech generation task.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@TableName("edu_speech_generation_task")
public class SpeechGenerationTaskEntity {
    @TableId("task_id")
    private String taskId;

    @TableField("release_id")
    private String releaseId;

    @TableField("term_id")
    private Long termId;

    @TableField("speech_text")
    private String speechText;

    @TableField("content_hash")
    private String contentHash;

    @TableField("object_key")
    private String objectKey;

    @TableField("task_status")
    private String taskStatus;

    @TableField("failure_code")
    private String failureCode;

    @TableField("failure_message")
    private String failureMessage;

    @TableField("provider_request_id")
    private String providerRequestId;

    @TableField("dispatched_at")
    private Instant dispatchedAt;

    @TableField("completed_at")
    private Instant completedAt;

    @TableField("created_at")
    private Instant createdAt;

    @TableField("updated_at")
    private Instant updatedAt;
}
