package com.sherwinzeng.mementomed.identity.infrastructure.messaging.inbox;

/**
 * Inbox decision returned before one message delivery is processed.
 *
 * @param attemptCount current delivery attempt number
 * @param terminal whether the event was already processed or dead-lettered
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record IdentityInboxReceipt(int attemptCount, boolean terminal) {
}
