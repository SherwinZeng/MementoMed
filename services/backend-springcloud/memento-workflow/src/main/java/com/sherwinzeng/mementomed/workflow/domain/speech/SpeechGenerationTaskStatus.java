package com.sherwinzeng.mementomed.workflow.domain.speech;

/**
 * Durable state of one canonical-term speech generation task.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public enum SpeechGenerationTaskStatus {
    PENDING,
    DISPATCHED,
    REUSED,
    SUCCEEDED,
    FAILED,
    CANCELLED;

    public boolean terminal() {
        return this == REUSED || this == SUCCEEDED || this == FAILED || this == CANCELLED;
    }
}
