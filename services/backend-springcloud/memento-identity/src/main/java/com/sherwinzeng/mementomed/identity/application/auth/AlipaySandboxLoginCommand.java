package com.sherwinzeng.mementomed.identity.application.auth;

import java.util.Objects;

/**
 * Command object for Alipay sandbox login verification.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param authorizationCode authorization code returned by Alipay after user authorization
 */
public record AlipaySandboxLoginCommand(String authorizationCode) {
    /**
     * Creates a normalized Alipay sandbox login command.
     *
     * @param authorizationCode authorization code returned by Alipay
     */
    public AlipaySandboxLoginCommand {
        Objects.requireNonNull(authorizationCode, "authorizationCode must not be null");
        authorizationCode = authorizationCode.trim();
        if (authorizationCode.isBlank()) {
            throw new IllegalArgumentException("authorizationCode must not be blank");
        }
    }
}
