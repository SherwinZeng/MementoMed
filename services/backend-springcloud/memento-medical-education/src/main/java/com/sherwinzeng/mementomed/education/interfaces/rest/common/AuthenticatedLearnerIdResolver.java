package com.sherwinzeng.mementomed.education.interfaces.rest.common;

import org.springframework.stereotype.Component;

/**
 * Resolves the canonical learner identifier propagated by the trusted gateway.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Component
public class AuthenticatedLearnerIdResolver {
    public Long requireLearnerId(String headerValue) {
        if (headerValue == null || headerValue.isBlank()) {
            throw new UnauthenticatedLearnerException("Authenticated learner identity is required");
        }
        try {
            long learnerId = Long.parseLong(headerValue.trim());
            if (learnerId <= 0) {
                throw new NumberFormatException("learnerId must be positive");
            }
            return learnerId;
        } catch (NumberFormatException ex) {
            throw new UnauthenticatedLearnerException("Authenticated learner identity is invalid");
        }
    }
}
