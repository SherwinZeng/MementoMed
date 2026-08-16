package com.sherwinzeng.mementomed.identity.domain.auth;

import java.time.Instant;
import java.util.Objects;

/**
 * Third-party account binding mapped to a local Memento Med user.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param id binding identifier
 * @param userId local Memento Med user identifier
 * @param provider social login provider
 * @param providerUserIdHash deterministic provider user identifier hash used for lookup
 * @param providerUserIdEncrypted encrypted provider user identifier payload
 * @param providerOpenId optional provider open id
 * @param providerUnionId optional provider union id
 * @param providerDisplayName optional provider display name
 * @param providerAvatarUrl optional provider avatar URL
 * @param sandbox whether this provider identity came from a sandbox environment
 * @param boundAt binding time
 * @param lastLoginAt latest login time through this provider
 */
public record SocialAccount(
        Long id,
        Long userId,
        SocialLoginProvider provider,
        String providerUserIdHash,
        String providerUserIdEncrypted,
        String providerOpenId,
        String providerUnionId,
        String providerDisplayName,
        String providerAvatarUrl,
        boolean sandbox,
        Instant boundAt,
        Instant lastLoginAt
) {
    /**
     * Creates a normalized social account binding.
     *
     * @param id binding identifier
     * @param userId local Memento Med user identifier
     * @param provider social login provider
     * @param providerUserIdHash deterministic provider user identifier hash used for lookup
     * @param providerUserIdEncrypted encrypted provider user identifier payload
     * @param providerOpenId optional provider open id
     * @param providerUnionId optional provider union id
     * @param providerDisplayName optional provider display name
     * @param providerAvatarUrl optional provider avatar URL
     * @param sandbox whether this provider identity came from a sandbox environment
     * @param boundAt binding time
     * @param lastLoginAt latest login time through this provider
     */
    public SocialAccount {
        Objects.requireNonNull(userId, "userId must not be null");
        Objects.requireNonNull(provider, "provider must not be null");
        Objects.requireNonNull(providerUserIdHash, "providerUserIdHash must not be null");
        Objects.requireNonNull(providerUserIdEncrypted, "providerUserIdEncrypted must not be null");
        providerUserIdHash = providerUserIdHash.trim();
        providerUserIdEncrypted = providerUserIdEncrypted.trim();
        if (providerUserIdHash.isBlank()) {
            throw new IllegalArgumentException("providerUserIdHash must not be blank");
        }
        if (providerUserIdEncrypted.isBlank()) {
            throw new IllegalArgumentException("providerUserIdEncrypted must not be blank");
        }
        Objects.requireNonNull(boundAt, "boundAt must not be null");
    }

    /**
     * Creates a new provider binding from a verified social principal.
     *
     * @param userId local Memento Med user identifier
     * @param principal verified social login principal
     * @param protectedIdentity protected provider identity
     * @param loginTime login time
     * @return social account binding ready to persist
     */
    public static SocialAccount bind(
            Long userId,
            SocialLoginPrincipal principal,
            ProtectedSocialIdentity protectedIdentity,
            Instant loginTime
    ) {
        Objects.requireNonNull(principal, "principal must not be null");
        Objects.requireNonNull(protectedIdentity, "protectedIdentity must not be null");
        Objects.requireNonNull(loginTime, "loginTime must not be null");
        return new SocialAccount(
                null,
                userId,
                principal.provider(),
                protectedIdentity.providerUserIdHash(),
                protectedIdentity.providerUserIdEncrypted(),
                null,
                null,
                principal.providerDisplayName(),
                principal.providerAvatarUrl(),
                principal.sandbox(),
                loginTime,
                loginTime
        );
    }

    /**
     * Records a successful login through this social account.
     *
     * @param loginTime login time
     * @return updated social account binding
     */
    public SocialAccount markLoggedIn(Instant loginTime) {
        Objects.requireNonNull(loginTime, "loginTime must not be null");
        return new SocialAccount(
                id,
                userId,
                provider,
                providerUserIdHash,
                providerUserIdEncrypted,
                providerOpenId,
                providerUnionId,
                providerDisplayName,
                providerAvatarUrl,
                sandbox,
                boundAt,
                loginTime
        );
    }
}
