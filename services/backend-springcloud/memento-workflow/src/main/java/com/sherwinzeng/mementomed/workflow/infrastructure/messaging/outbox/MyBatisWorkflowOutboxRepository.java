package com.sherwinzeng.mementomed.workflow.infrastructure.messaging.outbox;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sherwinzeng.mementomed.event.DomainEventEnvelope;
import com.sherwinzeng.mementomed.workflow.application.event.WorkflowDomainEventCancellation;
import com.sherwinzeng.mementomed.workflow.application.event.WorkflowDomainEventOutbox;

/**
 * MyBatis implementation of the medical-education transactional Outbox port.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Repository
public class MyBatisWorkflowOutboxRepository
        implements WorkflowDomainEventOutbox, WorkflowDomainEventCancellation {
    private static final int LAST_ERROR_LIMIT = 1000;

    private final WorkflowOutboxEventMapper mapper;
    private final ObjectMapper objectMapper;
    private final Clock clock;

    @Autowired
    public MyBatisWorkflowOutboxRepository(
            WorkflowOutboxEventMapper mapper,
            ObjectMapper objectMapper,
            Clock clock
    ) {
        this.mapper = Objects.requireNonNull(mapper, "mapper must not be null");
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    @Override
    public void append(DomainEventEnvelope<?> event) {
        Objects.requireNonNull(event, "event must not be null");
        Instant now = clock.instant();
        WorkflowOutboxEventEntity entity = new WorkflowOutboxEventEntity();
        entity.setEventId(event.eventId());
        entity.setEventType(event.eventType());
        entity.setEventVersion(event.eventVersion());
        entity.setAggregateType(event.aggregateType());
        entity.setAggregateId(event.aggregateId());
        entity.setRoutingKey(event.eventType());
        entity.setTraceId(event.traceId());
        entity.setPayloadJson(serialize(event));
        entity.setEventStatus(WorkflowOutboxEventStatus.PENDING.name());
        entity.setAttemptCount(0);
        entity.setNextAttemptAt(now);
        entity.setVersion(0);
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        if (mapper.insert(entity) != 1) {
            throw new IllegalStateException("Failed to append workflow Outbox event: " + event.eventId());
        }
    }

    public List<WorkflowOutboxEventEntity> findReady(Instant now, int limit) {
        LambdaQueryWrapper<WorkflowOutboxEventEntity> query = new LambdaQueryWrapper<>();
        query.in(WorkflowOutboxEventEntity::getEventStatus,
                        WorkflowOutboxEventStatus.PENDING.name(), WorkflowOutboxEventStatus.FAILED.name())
                .le(WorkflowOutboxEventEntity::getNextAttemptAt, now)
                .orderByAsc(WorkflowOutboxEventEntity::getCreatedAt)
                .last("LIMIT " + Math.max(1, limit));
        return mapper.selectList(query);
    }

    public boolean claim(WorkflowOutboxEventEntity event, Instant now) {
        return mapper.claim(event.getId(), event.getVersion(), now) == 1;
    }

    public void markPublished(Long id, Instant publishedAt) {
        LambdaUpdateWrapper<WorkflowOutboxEventEntity> update = new LambdaUpdateWrapper<>();
        update.eq(WorkflowOutboxEventEntity::getId, id)
                .eq(WorkflowOutboxEventEntity::getEventStatus, WorkflowOutboxEventStatus.PUBLISHING.name())
                .set(WorkflowOutboxEventEntity::getEventStatus, WorkflowOutboxEventStatus.PUBLISHED.name())
                .set(WorkflowOutboxEventEntity::getPublishedAt, publishedAt)
                .set(WorkflowOutboxEventEntity::getLastError, null)
                .set(WorkflowOutboxEventEntity::getUpdatedAt, publishedAt);
        if (mapper.update(null, update) != 1) {
            throw new IllegalStateException("Failed to mark workflow Outbox event published: " + id);
        }
    }

    public void markFailed(Long id, String error, Instant nextAttemptAt) {
        Instant now = clock.instant();
        LambdaUpdateWrapper<WorkflowOutboxEventEntity> update = new LambdaUpdateWrapper<>();
        update.eq(WorkflowOutboxEventEntity::getId, id)
                .eq(WorkflowOutboxEventEntity::getEventStatus, WorkflowOutboxEventStatus.PUBLISHING.name())
                .set(WorkflowOutboxEventEntity::getEventStatus, WorkflowOutboxEventStatus.FAILED.name())
                .set(WorkflowOutboxEventEntity::getNextAttemptAt, nextAttemptAt)
                .set(WorkflowOutboxEventEntity::getLastError, abbreviate(error))
                .set(WorkflowOutboxEventEntity::getUpdatedAt, now);
        mapper.update(null, update);
    }

    public int recoverStaleClaims(Duration timeout) {
        Instant now = clock.instant();
        return mapper.recoverStaleClaims(now.minus(timeout), now);
    }

    @Override
    public int cancelPendingGenerationEvents(String releaseId, Instant cancelledAt) {
        return mapper.cancelPendingGenerationEvents(releaseId, cancelledAt);
    }

    private String serialize(DomainEventEnvelope<?> event) {
        try {
            return objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Workflow domain event could not be serialized", exception);
        }
    }

    private String abbreviate(String error) {
        String normalized = error == null || error.isBlank() ? "Unknown publication failure" : error.strip();
        return normalized.length() <= LAST_ERROR_LIMIT ? normalized : normalized.substring(0, LAST_ERROR_LIMIT);
    }
}
