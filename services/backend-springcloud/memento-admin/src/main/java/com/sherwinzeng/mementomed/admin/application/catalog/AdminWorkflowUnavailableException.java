package com.sherwinzeng.mementomed.admin.application.catalog;

/**
 * Signals that the internal Workflow query dependency is unavailable.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public class AdminWorkflowUnavailableException extends RuntimeException {
    public AdminWorkflowUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
