package com.sherwinzeng.mementomed.identity.application.account.binding;

import java.util.Objects;

import com.sherwinzeng.mementomed.identity.domain.auth.ProtectedSocialIdentity;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginProvider;

/**
 * Short-lived verified provider identity awaiting current-phone confirmation.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param userId authenticated local user identifier
 * @param provider verified social provider
 * @param protectedIdentity encrypted and hashed provider identity
 * @param sandbox whether provider authorization used a sandbox
 * @param providerDisplayName optional provider display name
 * @param providerAvatarUrl optional provider avatar URL
 * @param operation binding operation inferred from current account state
 * @param currentPhoneNumberHash phone credential snapshot that must remain bound during confirmation
 */
public record AccountSocialBindingChallenge(
        Long userId,
        SocialLoginProvider provider,
        ProtectedSocialIdentity protectedIdentity,
        boolean sandbox,
        String providerDisplayName,
        String providerAvatarUrl,
        AccountSocialBindingOperation operation,
        String currentPhoneNumberHash
) {
    /** Normalizes one authenticated social binding challenge. */
    public AccountSocialBindingChallenge {
        Objects.requireNonNull(userId, "userId must not be null");
        Objects.requireNonNull(provider, "provider must not be null");
        Objects.requireNonNull(protectedIdentity, "protectedIdentity must not be null");
        Objects.requireNonNull(operation, "operation must not be null");
        Objects.requireNonNull(currentPhoneNumberHash, "currentPhoneNumberHash must not be null");
        currentPhoneNumberHash = currentPhoneNumberHash.trim();
        if (currentPhoneNumberHash.isBlank()) {
            throw new IllegalArgumentException("currentPhoneNumberHash must not be blank");
        }
        providerDisplayName = normalizeNullable(providerDisplayName);
        providerAvatarUrl = normalizeNullable(providerAvatarUrl);
    }

    private static String normalizeNullable(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
