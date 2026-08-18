package com.sherwinzeng.mementomed.workflow.domain.speech;

/**
 * Lifecycle of one immutable versioned medical vocabulary speech release.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public enum SpeechReleaseStatus {
    CREATED,
    DISPATCHING,
    GENERATING,
    VERIFYING,
    ACTIVATED,
    PARTIAL_FAILED,
    CANCELLED
}
