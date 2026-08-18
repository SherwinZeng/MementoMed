package com.sherwinzeng.mementomed.education.application.common;

/**
 * Signals that a requested learner-owned education resource does not exist.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public class EducationNotFoundException extends RuntimeException {
    public EducationNotFoundException(String message) {
        super(message);
    }
}
