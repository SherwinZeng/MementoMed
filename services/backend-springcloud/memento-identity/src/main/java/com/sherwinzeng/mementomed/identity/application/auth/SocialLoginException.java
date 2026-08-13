package com.sherwinzeng.mementomed.identity.application.auth;

import java.util.Objects;

/**
 * Application exception for third-party login failures.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public class SocialLoginException extends RuntimeException {
    private final String code;

    /**
     * Creates a social login exception with a stable API error code.
     *
     * @param code stable API error code
     * @param message developer-readable failure message
     */
    public SocialLoginException(String code, String message) {
        super(message);
        this.code = Objects.requireNonNull(code, "code must not be null");
    }

    /**
     * Creates a social login exception with a stable API error code and cause.
     *
     * @param code stable API error code
     * @param message developer-readable failure message
     * @param cause original cause
     */
    public SocialLoginException(String code, String message, Throwable cause) {
        super(message, cause);
        this.code = Objects.requireNonNull(code, "code must not be null");
    }

    /**
     * Returns the stable API error code.
     *
     * @return stable API error code
     */
    public String code() {
        return code;
    }
}
