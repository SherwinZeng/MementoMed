package com.sherwinzeng.mementomed.workflow.application.event;

/**
 * Transactional idempotency port for workflow result consumers.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface WorkflowInbox {
    boolean begin(String eventId, String eventType, String aggregateId);

    void markProcessed(String eventId);
}
