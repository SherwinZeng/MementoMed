package com.sherwinzeng.mementomed.workflow.infrastructure.messaging.outbox;

/**
 * Durable publication lifecycle for one workflow event.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public enum WorkflowOutboxEventStatus {
    PENDING,
    PUBLISHING,
    PUBLISHED,
    FAILED,
    CANCELLED
}
