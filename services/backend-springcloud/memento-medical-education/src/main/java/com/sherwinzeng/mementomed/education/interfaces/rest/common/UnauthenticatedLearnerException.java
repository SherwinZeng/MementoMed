package com.sherwinzeng.mementomed.education.interfaces.rest.common;

/**
 * Signals that trusted gateway learner identity is missing or malformed.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public class UnauthenticatedLearnerException extends RuntimeException {
    public UnauthenticatedLearnerException(String message) {
        super(message);
    }
}
