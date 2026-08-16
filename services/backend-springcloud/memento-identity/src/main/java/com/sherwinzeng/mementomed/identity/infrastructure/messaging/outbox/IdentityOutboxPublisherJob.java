package com.sherwinzeng.mementomed.identity.infrastructure.messaging.outbox;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.sherwinzeng.mementomed.identity.infrastructure.messaging.IdentityMessagingProperties;
import com.sherwinzeng.mementomed.identity.infrastructure.messaging.RabbitReliableMessagePublisher;

import lombok.extern.slf4j.Slf4j;

/**
 * Polls committed identity outbox rows and publishes them with RabbitMQ confirms.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Slf4j
@Component
@ConditionalOnProperty(
        prefix = "memento.identity.messaging",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class IdentityOutboxPublisherJob {
    private final MyBatisIdentityOutboxRepository outboxRepository;
    private final RabbitReliableMessagePublisher messagePublisher;
    private final IdentityMessagingProperties properties;

    @Autowired
    public IdentityOutboxPublisherJob(
            MyBatisIdentityOutboxRepository outboxRepository,
            RabbitReliableMessagePublisher messagePublisher,
            IdentityMessagingProperties properties
    ) {
        this.outboxRepository = Objects.requireNonNull(outboxRepository, "outboxRepository must not be null");
        this.messagePublisher = Objects.requireNonNull(messagePublisher, "messagePublisher must not be null");
        this.properties = Objects.requireNonNull(properties, "properties must not be null");
    }

    /**
     * Publishes one bounded outbox batch and recovers stale claims from terminated instances.
     */
    @Scheduled(fixedDelayString = "${memento.identity.messaging.outbox-poll-interval:1s}")
    public void publishReadyEvents() {
        int recoveredClaims = outboxRepository.recoverStaleClaims(properties.getOutboxClaimTimeout());
        if (recoveredClaims > 0) {
            log.warn("Recovered stale identity outbox claims, count={}", recoveredClaims);
        }

        Instant now = Instant.now();
        for (IdentityOutboxEventEntity event : outboxRepository.findReady(now, properties.getOutboxBatchSize())) {
            if (!outboxRepository.claim(event, now)) {
                continue;
            }
            publishClaimedEvent(event);
        }
    }

    private void publishClaimedEvent(IdentityOutboxEventEntity event) {
        try {
            messagePublisher.publish(
                    properties.getDomainExchange(),
                    event.getRoutingKey(),
                    event.getEventId(),
                    event.getPayloadJson(),
                    Map.of(
                            "memento-event-type", event.getEventType(),
                            "memento-event-version", event.getEventVersion(),
                            "memento-aggregate-id", event.getAggregateId()
                    )
            );
            outboxRepository.markPublished(event.getId(), Instant.now());
        } catch (RuntimeException exception) {
            int nextAttempt = event.getAttemptCount() + 1;
            Duration backoff = calculateBackoff(nextAttempt);
            outboxRepository.markFailed(
                    event.getId(),
                    exception.getMessage(),
                    Instant.now().plus(backoff)
            );
            log.warn(
                    "Identity outbox publication failed, eventId={}, nextAttemptIn={}",
                    event.getEventId(),
                    backoff,
                    exception
            );
        }
    }

    private Duration calculateBackoff(int attempt) {
        long multiplier = 1L << Math.min(Math.max(0, attempt - 1), 20);
        long candidateMillis;
        try {
            candidateMillis = Math.multiplyExact(properties.getOutboxInitialBackoff().toMillis(), multiplier);
        } catch (ArithmeticException exception) {
            candidateMillis = properties.getOutboxMaximumBackoff().toMillis();
        }
        return Duration.ofMillis(Math.min(candidateMillis, properties.getOutboxMaximumBackoff().toMillis()));
    }
}
