package com.sherwinzeng.mementomed.identity.infrastructure.messaging.outbox;

/**
 * Technical publication states for identity transactional outbox records.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public enum IdentityOutboxEventStatus {
    PENDING,
    PUBLISHING,
    PUBLISHED,
    FAILED
}
