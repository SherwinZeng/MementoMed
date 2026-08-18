package com.sherwinzeng.mementomed.education.application.common;

/**
 * Signals a valid request that conflicts with the learner's current education state.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public class EducationConflictException extends RuntimeException {
    public EducationConflictException(String message) {
        super(message);
    }
}
