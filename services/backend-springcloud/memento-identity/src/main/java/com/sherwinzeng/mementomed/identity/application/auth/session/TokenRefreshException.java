package com.sherwinzeng.mementomed.identity.application.auth.session;

/**
 * Stable application exception raised when refresh token rotation is rejected.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public class TokenRefreshException extends RuntimeException {
    private final String code;
    private final String messageKey;

    /**
     * Creates a refresh token failure with a stable code and localized message key.
     *
     * @param code stable machine-readable error code
     * @param messageKey backend i18n message key
     */
    public TokenRefreshException(String code, String messageKey) {
        super(code);
        this.code = code;
        this.messageKey = messageKey;
    }

    /**
     * Returns the stable machine-readable refresh failure code.
     *
     * @return refresh failure code
     */
    public String code() {
        return code;
    }

    /**
     * Returns the backend i18n key used for the user-facing response.
     *
     * @return localized message key
     */
    public String messageKey() {
        return messageKey;
    }
}
