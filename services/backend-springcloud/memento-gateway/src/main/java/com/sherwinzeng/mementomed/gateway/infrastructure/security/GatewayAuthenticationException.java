package com.sherwinzeng.mementomed.gateway.infrastructure.security;

/**
 * Exception raised when the gateway cannot authenticate an access token.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public class GatewayAuthenticationException extends RuntimeException {
    private final String code;

    /**
     * Creates a gateway authentication exception.
     *
     * @param code stable API error code
     * @param message error message
     */
    public GatewayAuthenticationException(String code, String message) {
        super(message);
        this.code = code;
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
