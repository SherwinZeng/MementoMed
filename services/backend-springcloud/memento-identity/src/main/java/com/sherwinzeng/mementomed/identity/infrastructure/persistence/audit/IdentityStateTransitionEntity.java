package com.sherwinzeng.mementomed.identity.infrastructure.persistence.audit;

import java.time.Instant;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Getter;
import lombok.Setter;

/**
 * MyBatis-Plus entity for identity state transition audit records.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@TableName("identity_state_transition_log")
public class IdentityStateTransitionEntity {
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @TableField("aggregate_type")
    private String aggregateType;

    @TableField("aggregate_id")
    private String aggregateId;

    @TableField("from_state")
    private String fromState;

    @TableField("to_state")
    private String toState;

    @TableField("transition_event")
    private String transitionEvent;

    @TableField("domain_event_id")
    private String domainEventId;

    @TableField("reason")
    private String reason;

    @TableField("occurred_at")
    private Instant occurredAt;
}
