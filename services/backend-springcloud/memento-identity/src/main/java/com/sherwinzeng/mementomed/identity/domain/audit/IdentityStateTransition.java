package com.sherwinzeng.mementomed.identity.domain.audit;

import java.time.Instant;
import java.util.Objects;

/**
 * Immutable audit record for one identity aggregate state transition.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record IdentityStateTransition(
        Long id,
        String aggregateType,
        String aggregateId,
        String fromState,
        String toState,
        String transitionEvent,
        String domainEventId,
        String reason,
        Instant occurredAt
) {
    private static final int MAX_REASON_LENGTH = 1000;

    /**
     * Normalizes state transition audit data.
     */
    public IdentityStateTransition {
        aggregateType = requireText(aggregateType, "aggregateType");
        aggregateId = requireText(aggregateId, "aggregateId");
        fromState = fromState == null ? null : fromState.trim();
        toState = requireText(toState, "toState");
        transitionEvent = requireText(transitionEvent, "transitionEvent");
        domainEventId = domainEventId == null ? null : domainEventId.trim();
        reason = normalizeReason(reason);
        Objects.requireNonNull(occurredAt, "occurredAt must not be null");
    }

    private static String normalizeReason(String reason) {
        if (reason == null || reason.isBlank()) {
            return null;
        }
        String normalized = reason.trim();
        return normalized.length() <= MAX_REASON_LENGTH
                ? normalized
                : normalized.substring(0, MAX_REASON_LENGTH);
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
