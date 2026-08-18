package com.sherwinzeng.mementomed.workflow.application.event;

import com.sherwinzeng.mementomed.event.DomainEventEnvelope;

/**
 * Application port for atomically appending workflow events to the selected local datasource.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface WorkflowDomainEventOutbox {
    void append(DomainEventEnvelope<?> event);
}
