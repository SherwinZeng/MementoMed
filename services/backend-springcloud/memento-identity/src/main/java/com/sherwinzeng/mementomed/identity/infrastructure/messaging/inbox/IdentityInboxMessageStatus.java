package com.sherwinzeng.mementomed.identity.infrastructure.messaging.inbox;

/**
 * Idempotent processing states for identity inbound messages.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public enum IdentityInboxMessageStatus {
    PROCESSING,
    RETRY_PENDING,
    PROCESSED,
    DEAD
}
