package com.sherwinzeng.mementomed.identity.infrastructure.messaging.inbox;

import java.time.Instant;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Getter;
import lombok.Setter;

/**
 * MyBatis-Plus entity for idempotent identity message consumption.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@TableName("identity_inbox_message")
public class IdentityInboxMessageEntity {
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @TableField("event_id")
    private String eventId;

    @TableField("event_type")
    private String eventType;

    @TableField("aggregate_id")
    private String aggregateId;

    @TableField("message_status")
    private String messageStatus;

    @TableField("attempt_count")
    private Integer attemptCount;

    @TableField("last_error")
    private String lastError;

    @TableField("processed_at")
    private Instant processedAt;

    @TableField("created_at")
    private Instant createdAt;

    @TableField("updated_at")
    private Instant updatedAt;
}
