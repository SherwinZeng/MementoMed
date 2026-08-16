package com.sherwinzeng.mementomed.identity.application.auth.social;

import java.util.Objects;

import com.sherwinzeng.mementomed.identity.domain.auth.IdentityClientType;

/**
 * Device context supplied after an external identity provider verifies a learner.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param clientType client surface that initiated authentication
 * @param installationId app-scoped installation identifier
 * @param deviceName human-readable device name
 */
public record VerifiedSocialLoginCommand(
        IdentityClientType clientType,
        String installationId,
        String deviceName
) {
    /** Normalizes the verified social login device context. */
    public VerifiedSocialLoginCommand {
        Objects.requireNonNull(clientType, "clientType must not be null");
        installationId = normalize(installationId);
        deviceName = normalize(deviceName);
    }

    private static String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
