package com.sherwinzeng.mementomed.identity.application.auth.dev;

import java.util.Objects;

import com.sherwinzeng.mementomed.identity.domain.auth.IdentityClientType;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginProvider;

/**
 * Command for simulating a verified social identity during local development.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param provider simulated external login provider
 * @param clientType client surface that requested login
 * @param deviceId optional client installation identifier
 * @param deviceName optional human-readable device name
 */
public record DevSocialLoginCommand(
        SocialLoginProvider provider,
        IdentityClientType clientType,
        String deviceId,
        String deviceName
) {
    /**
     * Creates a normalized development social login command.
     */
    public DevSocialLoginCommand {
        Objects.requireNonNull(provider, "provider must not be null");
        if (provider == SocialLoginProvider.PHONE || provider == SocialLoginProvider.DEV) {
            throw new IllegalArgumentException("Development social login requires an external provider.");
        }
        clientType = clientType == null ? IdentityClientType.APP : clientType;
        deviceId = normalizeNullable(deviceId);
        deviceName = normalizeNullable(deviceName);
    }

    private static String normalizeNullable(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
