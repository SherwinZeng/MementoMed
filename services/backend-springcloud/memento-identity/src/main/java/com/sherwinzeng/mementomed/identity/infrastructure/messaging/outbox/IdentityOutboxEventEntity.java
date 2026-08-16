package com.sherwinzeng.mementomed.identity.infrastructure.messaging.outbox;

import java.time.Instant;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Getter;
import lombok.Setter;

/**
 * MyBatis-Plus entity for identity transactional outbox records.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@TableName("identity_outbox_event")
public class IdentityOutboxEventEntity {
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @TableField("event_id")
    private String eventId;

    @TableField("event_type")
    private String eventType;

    @TableField("event_version")
    private Integer eventVersion;

    @TableField("aggregate_type")
    private String aggregateType;

    @TableField("aggregate_id")
    private String aggregateId;

    @TableField("routing_key")
    private String routingKey;

    @TableField("payload_json")
    private String payloadJson;

    @TableField("event_status")
    private String eventStatus;

    @TableField("attempt_count")
    private Integer attemptCount;

    @TableField("next_attempt_at")
    private Instant nextAttemptAt;

    @TableField("published_at")
    private Instant publishedAt;

    @TableField("last_error")
    private String lastError;

    @TableField("version")
    private Integer version;

    @TableField("created_at")
    private Instant createdAt;

    @TableField("updated_at")
    private Instant updatedAt;
}
