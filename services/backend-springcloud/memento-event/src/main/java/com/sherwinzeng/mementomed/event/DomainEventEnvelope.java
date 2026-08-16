package com.sherwinzeng.mementomed.event;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Versioned envelope shared by reliable Memento Med domain events.
 *
 * @param eventId globally unique event identifier used for idempotency
 * @param eventType stable event type including its contract version
 * @param eventVersion numeric event contract version
 * @param aggregateType aggregate category that produced the event
 * @param aggregateId aggregate business identifier
 * @param occurredAt time when the domain event occurred
 * @param traceId distributed trace identifier when available
 * @param payload event-specific immutable payload
 * @param <T> event payload type
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record DomainEventEnvelope<T>(
        String eventId,
        String eventType,
        int eventVersion,
        String aggregateType,
        String aggregateId,
        Instant occurredAt,
        String traceId,
        T payload
) {
    /**
     * Validates a domain event envelope before persistence or publication.
     */
    public DomainEventEnvelope {
        eventId = requireText(eventId, "eventId");
        eventType = requireText(eventType, "eventType");
        if (eventVersion < 1) {
            throw new IllegalArgumentException("eventVersion must be positive");
        }
        aggregateType = requireText(aggregateType, "aggregateType");
        aggregateId = requireText(aggregateId, "aggregateId");
        Objects.requireNonNull(occurredAt, "occurredAt must not be null");
        traceId = traceId == null ? "" : traceId.trim();
        Objects.requireNonNull(payload, "payload must not be null");
    }

    /**
     * Creates a new event envelope using a random id and the current time.
     *
     * @param eventType stable event type including its contract version
     * @param eventVersion numeric event contract version
     * @param aggregateType aggregate category
     * @param aggregateId aggregate business identifier
     * @param traceId distributed trace identifier when available
     * @param payload immutable event payload
     * @param <T> event payload type
     * @return newly created event envelope
     */
    public static <T> DomainEventEnvelope<T> create(
            String eventType,
            int eventVersion,
            String aggregateType,
            String aggregateId,
            String traceId,
            T payload
    ) {
        return new DomainEventEnvelope<>(
                UUID.randomUUID().toString(),
                eventType,
                eventVersion,
                aggregateType,
                aggregateId,
                Instant.now(),
                traceId,
                payload
        );
    }

    private static String requireText(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        String normalized = value.trim();
        if (normalized.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return normalized;
    }
}
