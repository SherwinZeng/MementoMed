package com.sherwinzeng.mementomed.workflow.infrastructure.messaging.inbox;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.sherwinzeng.mementomed.workflow.application.event.WorkflowInbox;

/**
 * Transaction-scoped Inbox implementation; failed business handling rolls back its claim.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Repository
public class MyBatisWorkflowInbox implements WorkflowInbox {
    private static final String PROCESSING = "PROCESSING";
    private static final String PROCESSED = "PROCESSED";

    private final WorkflowInboxMessageMapper mapper;
    private final Clock clock;

    @Autowired
    public MyBatisWorkflowInbox(WorkflowInboxMessageMapper mapper, Clock clock) {
        this.mapper = Objects.requireNonNull(mapper, "mapper must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    @Override
    public boolean begin(String eventId, String eventType, String aggregateId) {
        Instant now = clock.instant();
        WorkflowInboxMessageEntity entity = new WorkflowInboxMessageEntity();
        entity.setEventId(eventId);
        entity.setEventType(eventType);
        entity.setAggregateId(aggregateId);
        entity.setMessageStatus(PROCESSING);
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        return mapper.insertIgnore(entity) == 1;
    }

    @Override
    public void markProcessed(String eventId) {
        Instant now = clock.instant();
        LambdaUpdateWrapper<WorkflowInboxMessageEntity> update = new LambdaUpdateWrapper<>();
        update.eq(WorkflowInboxMessageEntity::getEventId, eventId)
                .eq(WorkflowInboxMessageEntity::getMessageStatus, PROCESSING)
                .set(WorkflowInboxMessageEntity::getMessageStatus, PROCESSED)
                .set(WorkflowInboxMessageEntity::getProcessedAt, now)
                .set(WorkflowInboxMessageEntity::getUpdatedAt, now);
        if (mapper.update(null, update) != 1) {
            throw new IllegalStateException("Failed to complete Workflow Inbox message: " + eventId);
        }
    }
}
