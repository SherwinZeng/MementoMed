package com.sherwinzeng.mementomed.identity.application.account;

/**
 * Application exception for identity account profile queries.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public class AccountProfileException extends RuntimeException {
    private final String code;

    /**
     * Creates an account profile exception with a stable response code.
     *
     * @param code stable response code
     * @param message human-readable failure message
     */
    public AccountProfileException(String code, String message) {
        super(message);
        this.code = code;
    }

    /**
     * Creates an account profile exception while retaining the infrastructure failure.
     *
     * @param code stable response code
     * @param message human-readable failure message
     * @param cause underlying failure
     */
    public AccountProfileException(String code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    /**
     * Returns the stable response code.
     *
     * @return stable response code
     */
    public String code() {
        return code;
    }
}
