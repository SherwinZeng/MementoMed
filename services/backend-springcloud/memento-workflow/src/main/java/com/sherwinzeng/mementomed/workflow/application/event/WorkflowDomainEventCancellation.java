package com.sherwinzeng.mementomed.workflow.application.event;

import java.time.Instant;

/**
 * Application port preventing unpublished generation events from leaving a cancelled release.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface WorkflowDomainEventCancellation {
    int cancelPendingGenerationEvents(String releaseId, Instant cancelledAt);
}
