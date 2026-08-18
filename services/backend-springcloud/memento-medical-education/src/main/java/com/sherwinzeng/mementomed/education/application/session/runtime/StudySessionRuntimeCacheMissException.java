package com.sherwinzeng.mementomed.education.application.session.runtime;

/**
 * Signals that an active Redis session must be rebuilt from its MySQL inventory.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public class StudySessionRuntimeCacheMissException extends RuntimeException {
    public StudySessionRuntimeCacheMissException(String sessionId) {
        super("Active study runtime does not exist: " + sessionId);
    }
}
