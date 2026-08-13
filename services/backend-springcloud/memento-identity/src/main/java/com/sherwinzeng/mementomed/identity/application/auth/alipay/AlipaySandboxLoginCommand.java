package com.sherwinzeng.mementomed.identity.application.auth.alipay;

import java.util.Objects;

import com.sherwinzeng.mementomed.identity.domain.auth.IdentityClientType;

/**
 * Command object for Alipay sandbox login verification.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param authorizationCode authorization code returned by Alipay after user authorization
 * @param clientType client surface that requested login
 * @param deviceId optional client device identifier
 * @param deviceName optional human-readable client device name
 */
public record AlipaySandboxLoginCommand(
        String authorizationCode,
        IdentityClientType clientType,
        String deviceId,
        String deviceName
) {
    /**
     * Creates a normalized Alipay sandbox login command.
     *
     * @param authorizationCode authorization code returned by Alipay
     * @param clientType client surface that requested login
     * @param deviceId optional client device identifier
     * @param deviceName optional human-readable client device name
     */
    public AlipaySandboxLoginCommand {
        Objects.requireNonNull(authorizationCode, "authorizationCode must not be null");
        authorizationCode = authorizationCode.trim();
        if (authorizationCode.isBlank()) {
            throw new IllegalArgumentException("authorizationCode must not be blank");
        }
        if (clientType == null) {
            clientType = IdentityClientType.APP;
        }
        deviceId = normalizeBlankToNull(deviceId);
        deviceName = normalizeBlankToNull(deviceName);
    }

    /**
     * Creates an app login command for tests and native app callers.
     *
     * @param authorizationCode authorization code returned by Alipay
     */
    public AlipaySandboxLoginCommand(String authorizationCode) {
        this(authorizationCode, IdentityClientType.APP, null, null);
    }

    private static String normalizeBlankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
