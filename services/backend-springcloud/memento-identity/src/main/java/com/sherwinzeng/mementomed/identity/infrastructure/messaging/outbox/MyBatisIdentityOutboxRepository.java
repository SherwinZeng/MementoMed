package com.sherwinzeng.mementomed.identity.infrastructure.messaging.outbox;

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
import com.sherwinzeng.mementomed.identity.application.event.IdentityDomainEventOutbox;

/**
 * MyBatis-Plus transactional outbox implementation for identity domain events.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Repository
public class MyBatisIdentityOutboxRepository implements IdentityDomainEventOutbox {
    private static final int LAST_ERROR_LIMIT = 1000;

    private final IdentityOutboxEventMapper outboxEventMapper;
    private final ObjectMapper objectMapper;

    @Autowired
    public MyBatisIdentityOutboxRepository(
            IdentityOutboxEventMapper outboxEventMapper,
            ObjectMapper objectMapper
    ) {
        this.outboxEventMapper = Objects.requireNonNull(outboxEventMapper, "outboxEventMapper must not be null");
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper must not be null");
    }

    @Override
    public void append(DomainEventEnvelope<?> event) {
        Objects.requireNonNull(event, "event must not be null");
        Instant now = Instant.now();
        IdentityOutboxEventEntity entity = new IdentityOutboxEventEntity();
        entity.setEventId(event.eventId());
        entity.setEventType(event.eventType());
        entity.setEventVersion(event.eventVersion());
        entity.setAggregateType(event.aggregateType());
        entity.setAggregateId(event.aggregateId());
        entity.setRoutingKey(event.eventType());
        entity.setPayloadJson(serialize(event));
        entity.setEventStatus(IdentityOutboxEventStatus.PENDING.name());
        entity.setAttemptCount(0);
        entity.setNextAttemptAt(now);
        entity.setVersion(0);
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        outboxEventMapper.insert(entity);
    }

    /**
     * Finds publication-ready events without claiming them.
     *
     * @param now scheduling time
     * @param limit maximum records
     * @return ready outbox entities
     */
    public List<IdentityOutboxEventEntity> findReady(Instant now, int limit) {
        LambdaQueryWrapper<IdentityOutboxEventEntity> query = new LambdaQueryWrapper<IdentityOutboxEventEntity>()
                .in(
                        IdentityOutboxEventEntity::getEventStatus,
                        IdentityOutboxEventStatus.PENDING.name(),
                        IdentityOutboxEventStatus.FAILED.name()
                )
                .le(IdentityOutboxEventEntity::getNextAttemptAt, now)
                .orderByAsc(IdentityOutboxEventEntity::getCreatedAt)
                .last("LIMIT " + Math.max(1, limit));
        return outboxEventMapper.selectList(query);
    }

    /**
     * Claims an event using its current optimistic version.
     *
     * @param event outbox event
     * @param now claim time
     * @return {@code true} when this instance owns the claim
     */
    public boolean claim(IdentityOutboxEventEntity event, Instant now) {
        return outboxEventMapper.claim(event.getId(), event.getVersion(), now) == 1;
    }

    /**
     * Marks a confirmed RabbitMQ publication as complete.
     */
    public void markPublished(Long id, Instant publishedAt) {
        LambdaUpdateWrapper<IdentityOutboxEventEntity> update = new LambdaUpdateWrapper<IdentityOutboxEventEntity>()
                .eq(IdentityOutboxEventEntity::getId, id)
                .eq(IdentityOutboxEventEntity::getEventStatus, IdentityOutboxEventStatus.PUBLISHING.name())
                .set(IdentityOutboxEventEntity::getEventStatus, IdentityOutboxEventStatus.PUBLISHED.name())
                .set(IdentityOutboxEventEntity::getPublishedAt, publishedAt)
                .set(IdentityOutboxEventEntity::getLastError, null)
                .set(IdentityOutboxEventEntity::getUpdatedAt, publishedAt);
        outboxEventMapper.update(null, update);
    }

    /**
     * Schedules a failed publication for exponential backoff retry.
     */
    public void markFailed(Long id, String error, Instant nextAttemptAt) {
        Instant now = Instant.now();
        LambdaUpdateWrapper<IdentityOutboxEventEntity> update = new LambdaUpdateWrapper<IdentityOutboxEventEntity>()
                .eq(IdentityOutboxEventEntity::getId, id)
                .eq(IdentityOutboxEventEntity::getEventStatus, IdentityOutboxEventStatus.PUBLISHING.name())
                .set(IdentityOutboxEventEntity::getEventStatus, IdentityOutboxEventStatus.FAILED.name())
                .set(IdentityOutboxEventEntity::getNextAttemptAt, nextAttemptAt)
                .set(IdentityOutboxEventEntity::getLastError, abbreviate(error))
                .set(IdentityOutboxEventEntity::getUpdatedAt, now);
        outboxEventMapper.update(null, update);
    }

    /**
     * Releases stale publication claims after an instance crash.
     */
    public int recoverStaleClaims(Duration timeout) {
        Instant now = Instant.now();
        return outboxEventMapper.recoverStaleClaims(now.minus(timeout), now);
    }

    private String serialize(DomainEventEnvelope<?> event) {
        try {
            return objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Identity domain event could not be serialized", exception);
        }
    }

    private String abbreviate(String error) {
        String normalized = error == null || error.isBlank() ? "Unknown publication failure" : error.trim();
        return normalized.length() <= LAST_ERROR_LIMIT ? normalized : normalized.substring(0, LAST_ERROR_LIMIT);
    }
}
