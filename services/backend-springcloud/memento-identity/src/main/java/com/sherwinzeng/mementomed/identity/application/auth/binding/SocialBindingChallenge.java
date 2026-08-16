package com.sherwinzeng.mementomed.identity.application.auth.binding;

import java.util.Objects;

import com.sherwinzeng.mementomed.identity.domain.auth.IdentityClientType;
import com.sherwinzeng.mementomed.identity.domain.auth.ProtectedSocialIdentity;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginProvider;

/**
 * Short-lived verified social identity awaiting mandatory phone binding.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param provider verified social login provider
 * @param protectedIdentity encrypted and hashed provider identity
 * @param sandbox whether the provider identity belongs to a sandbox
 * @param providerDisplayName optional provider display name
 * @param providerAvatarUrl optional provider avatar source URL
 * @param clientType client surface that initiated login
 * @param deviceId optional client installation identifier
 * @param deviceName optional human-readable device name
 * @param existingUserId legacy provider account user awaiting phone completion
 */
public record SocialBindingChallenge(
        SocialLoginProvider provider,
        ProtectedSocialIdentity protectedIdentity,
        boolean sandbox,
        String providerDisplayName,
        String providerAvatarUrl,
        IdentityClientType clientType,
        String deviceId,
        String deviceName,
        Long existingUserId
) {
    /**
     * Normalizes one verified social binding challenge.
     */
    public SocialBindingChallenge {
        Objects.requireNonNull(provider, "provider must not be null");
        Objects.requireNonNull(protectedIdentity, "protectedIdentity must not be null");
        Objects.requireNonNull(clientType, "clientType must not be null");
        providerDisplayName = normalizeNullable(providerDisplayName);
        providerAvatarUrl = normalizeNullable(providerAvatarUrl);
        deviceId = normalizeNullable(deviceId);
        deviceName = normalizeNullable(deviceName);
    }

    private static String normalizeNullable(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
