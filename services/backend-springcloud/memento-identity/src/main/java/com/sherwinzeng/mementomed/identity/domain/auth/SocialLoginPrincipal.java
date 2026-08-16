package com.sherwinzeng.mementomed.identity.domain.auth;

import java.util.Objects;

/**
 * Verified third-party identity principal used by the identity bounded context.
 *
 * <p>The principal intentionally does not expose provider access tokens to REST clients. Provider
 * tokens should be stored server-side after user persistence is introduced.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param provider social login provider
 * @param providerUserId unique user identifier from the provider
 * @param sandbox whether the identity was verified against a sandbox gateway
 * @param accessTokenExpiresIn provider access token lifetime in seconds
 * @param refreshTokenExpiresIn provider refresh token lifetime in seconds
 * @param providerDisplayName optional display name returned by the provider
 * @param providerAvatarUrl optional avatar URL returned by the provider
 */
public record SocialLoginPrincipal(
        SocialLoginProvider provider,
        String providerUserId,
        boolean sandbox,
        long accessTokenExpiresIn,
        long refreshTokenExpiresIn,
        String providerDisplayName,
        String providerAvatarUrl
) {
    /**
     * Creates a principal when the provider did not grant profile information.
     *
     * @param provider social login provider
     * @param providerUserId unique user identifier from the provider
     * @param sandbox whether the identity was verified against a sandbox gateway
     * @param accessTokenExpiresIn provider access token lifetime in seconds
     * @param refreshTokenExpiresIn provider refresh token lifetime in seconds
     */
    public SocialLoginPrincipal(
            SocialLoginProvider provider,
            String providerUserId,
            boolean sandbox,
            long accessTokenExpiresIn,
            long refreshTokenExpiresIn
    ) {
        this(provider, providerUserId, sandbox, accessTokenExpiresIn, refreshTokenExpiresIn, null, null);
    }

    /**
     * Creates a normalized third-party identity principal.
     *
     * @param provider social login provider
     * @param providerUserId unique user identifier from the provider
     * @param sandbox whether the identity was verified against a sandbox gateway
     * @param accessTokenExpiresIn provider access token lifetime in seconds
     * @param refreshTokenExpiresIn provider refresh token lifetime in seconds
     */
    public SocialLoginPrincipal {
        Objects.requireNonNull(provider, "provider must not be null");
        Objects.requireNonNull(providerUserId, "providerUserId must not be null");
        providerUserId = providerUserId.trim();
        if (providerUserId.isBlank()) {
            throw new IllegalArgumentException("providerUserId must not be blank");
        }
        if (accessTokenExpiresIn < 0) {
            throw new IllegalArgumentException("accessTokenExpiresIn must not be negative");
        }
        if (refreshTokenExpiresIn < 0) {
            throw new IllegalArgumentException("refreshTokenExpiresIn must not be negative");
        }
        providerDisplayName = normalizeNullable(providerDisplayName);
        providerAvatarUrl = normalizeNullable(providerAvatarUrl);
    }

    private static String normalizeNullable(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
