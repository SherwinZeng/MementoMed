package com.sherwinzeng.mementomed.workflow.infrastructure.messaging.inbox;

import java.time.Instant;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Getter;
import lombok.Setter;

/**
 * Persistence entity for idempotent Go worker result consumption.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@TableName("workflow_inbox_message")
public class WorkflowInboxMessageEntity {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    @TableField("event_id")
    private String eventId;
    @TableField("event_type")
    private String eventType;
    @TableField("aggregate_id")
    private String aggregateId;
    @TableField("message_status")
    private String messageStatus;
    @TableField("processed_at")
    private Instant processedAt;
    @TableField("created_at")
    private Instant createdAt;
    @TableField("updated_at")
    private Instant updatedAt;
}
