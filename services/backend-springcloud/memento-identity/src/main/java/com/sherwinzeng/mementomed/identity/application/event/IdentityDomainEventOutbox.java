package com.sherwinzeng.mementomed.identity.application.event;

import com.sherwinzeng.mementomed.event.DomainEventEnvelope;

/**
 * Application port for atomically appending identity domain events to the local outbox.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface IdentityDomainEventOutbox {
    /**
     * Persists an event in the caller's local database transaction.
     *
     * @param event domain event envelope
     */
    void append(DomainEventEnvelope<?> event);
}
