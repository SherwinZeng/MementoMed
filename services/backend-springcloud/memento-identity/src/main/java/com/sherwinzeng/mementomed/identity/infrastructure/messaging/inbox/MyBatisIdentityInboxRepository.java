package com.sherwinzeng.mementomed.identity.infrastructure.messaging.inbox;

import java.time.Instant;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.sherwinzeng.mementomed.identity.infrastructure.messaging.IdentityMessagingProperties;

/**
 * MyBatis-Plus inbox repository providing durable idempotency for RabbitMQ consumers.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Repository
public class MyBatisIdentityInboxRepository {
    private static final int LAST_ERROR_LIMIT = 1000;

    private final IdentityInboxMessageMapper inboxMessageMapper;
    private final IdentityMessagingProperties messagingProperties;

    @Autowired
    public MyBatisIdentityInboxRepository(
            IdentityInboxMessageMapper inboxMessageMapper,
            IdentityMessagingProperties messagingProperties
    ) {
        this.inboxMessageMapper = Objects.requireNonNull(inboxMessageMapper, "inboxMessageMapper must not be null");
        this.messagingProperties = Objects.requireNonNull(
                messagingProperties,
                "messagingProperties must not be null"
        );
    }

    /**
     * Starts or resumes idempotent processing for one event delivery.
     *
     * @param eventId stable event identifier
     * @param eventType stable event type
     * @param aggregateId aggregate identifier
     * @return processing receipt containing attempt and terminal status
     */
    @Transactional(rollbackFor = Exception.class)
    public IdentityInboxReceipt begin(String eventId, String eventType, String aggregateId) {
        IdentityInboxMessageEntity initialMessage = createFirstAttempt(eventId, eventType, aggregateId);
        if (inboxMessageMapper.insertIgnore(initialMessage) == 1) {
            return new IdentityInboxReceipt(1, false);
        }

        IdentityInboxMessageEntity existing = findByEventId(eventId);
        if (existing == null) {
            throw new IllegalStateException("Identity inbox record could not be created: " + eventId);
        }
        IdentityInboxMessageStatus status = IdentityInboxMessageStatus.valueOf(existing.getMessageStatus());
        if (status == IdentityInboxMessageStatus.PROCESSED || status == IdentityInboxMessageStatus.DEAD) {
            return new IdentityInboxReceipt(existing.getAttemptCount(), true);
        }

        Instant now = Instant.now();
        Instant staleBefore = now.minus(messagingProperties.getInboxProcessingTimeout());
        int claimed = inboxMessageMapper.claimForProcessing(eventId.trim(), now, staleBefore);
        if (claimed == 0) {
            return new IdentityInboxReceipt(existing.getAttemptCount(), true);
        }
        IdentityInboxMessageEntity claimedMessage = findByEventId(eventId);
        if (claimedMessage == null) {
            throw new IllegalStateException("Claimed identity inbox record could not be loaded: " + eventId);
        }
        return new IdentityInboxReceipt(claimedMessage.getAttemptCount(), false);
    }

    /**
     * Marks one event as fully processed.
     */
    public void markProcessed(String eventId) {
        Instant now = Instant.now();
        updateStatus(eventId, IdentityInboxMessageStatus.PROCESSED, null, now, now);
    }

    /**
     * Marks one event as durably scheduled for another delayed attempt.
     */
    public void markRetryPending(String eventId, String error) {
        Instant now = Instant.now();
        updateStatus(eventId, IdentityInboxMessageStatus.RETRY_PENDING, error, null, now);
    }

    /**
     * Marks one event as terminal after it has been copied to the dead-letter queue.
     */
    public void markDead(String eventId, String error) {
        Instant now = Instant.now();
        updateStatus(eventId, IdentityInboxMessageStatus.DEAD, error, now, now);
    }

    private IdentityInboxMessageEntity createFirstAttempt(String eventId, String eventType, String aggregateId) {
        Instant now = Instant.now();
        IdentityInboxMessageEntity entity = new IdentityInboxMessageEntity();
        entity.setId(IdWorker.getId());
        entity.setEventId(eventId);
        entity.setEventType(eventType);
        entity.setAggregateId(aggregateId);
        entity.setMessageStatus(IdentityInboxMessageStatus.PROCESSING.name());
        entity.setAttemptCount(1);
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        return entity;
    }

    private IdentityInboxMessageEntity findByEventId(String eventId) {
        LambdaQueryWrapper<IdentityInboxMessageEntity> query = new LambdaQueryWrapper<IdentityInboxMessageEntity>()
                .eq(IdentityInboxMessageEntity::getEventId, eventId.trim());
        return inboxMessageMapper.selectOne(query);
    }

    private void updateStatus(
            String eventId,
            IdentityInboxMessageStatus status,
            String error,
            Instant processedAt,
            Instant updatedAt
    ) {
        LambdaUpdateWrapper<IdentityInboxMessageEntity> update = new LambdaUpdateWrapper<IdentityInboxMessageEntity>()
                .eq(IdentityInboxMessageEntity::getEventId, eventId.trim())
                .set(IdentityInboxMessageEntity::getMessageStatus, status.name())
                .set(IdentityInboxMessageEntity::getLastError, abbreviate(error))
                .set(IdentityInboxMessageEntity::getProcessedAt, processedAt)
                .set(IdentityInboxMessageEntity::getUpdatedAt, updatedAt);
        inboxMessageMapper.update(null, update);
    }

    private String abbreviate(String error) {
        if (error == null || error.isBlank()) {
            return null;
        }
        String normalized = error.trim();
        return normalized.length() <= LAST_ERROR_LIMIT ? normalized : normalized.substring(0, LAST_ERROR_LIMIT);
    }
}
