package com.sherwinzeng.mementomed.identity.domain.auth;

import java.time.Instant;
import java.util.Objects;

/**
 * Server-side refresh token session stored as a hash for safe session renewal.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param id refresh token record identifier
 * @param userId local Memento Med user identifier
 * @param tokenId opaque refresh token identifier
 * @param tokenFamilyId stable token family identifier retained across rotation
 * @param tokenHash SHA-256 hash of the refresh token value
 * @param loginProvider provider that authenticated the login session
 * @param sandbox whether the original provider authentication used a sandbox
 * @param clientType client surface that owns this refresh token
 * @param deviceId optional client device identifier
 * @param deviceName optional human-readable client device name
 * @param issuedAt issuing time
 * @param expiresAt expiration time
 * @param lastUsedAt latest token usage time
 * @param revokedAt revocation time
 * @param revokeReason revocation reason
 * @param replacedByTokenId replacement token id when rotation occurs
 */
public record RefreshTokenSession(
        Long id,
        Long userId,
        String tokenId,
        String tokenFamilyId,
        String tokenHash,
        SocialLoginProvider loginProvider,
        boolean sandbox,
        IdentityClientType clientType,
        String deviceId,
        String deviceName,
        Instant issuedAt,
        Instant expiresAt,
        Instant lastUsedAt,
        Instant revokedAt,
        String revokeReason,
        String replacedByTokenId
) {
    /**
     * Creates a normalized refresh token session.
     *
     * @param id refresh token record identifier
     * @param userId local Memento Med user identifier
     * @param tokenId opaque refresh token identifier
     * @param tokenHash SHA-256 hash of the refresh token value
     * @param clientType client surface that owns this refresh token
     * @param deviceName optional human-readable client device name
     * @param issuedAt issuing time
     * @param expiresAt expiration time
     * @param lastUsedAt latest token usage time
     * @param revokedAt revocation time
     * @param revokeReason revocation reason
     * @param replacedByTokenId replacement token id when rotation occurs
     */
    public RefreshTokenSession {
        Objects.requireNonNull(userId, "userId must not be null");
        Objects.requireNonNull(tokenId, "tokenId must not be null");
        Objects.requireNonNull(tokenFamilyId, "tokenFamilyId must not be null");
        Objects.requireNonNull(tokenHash, "tokenHash must not be null");
        Objects.requireNonNull(loginProvider, "loginProvider must not be null");
        Objects.requireNonNull(clientType, "clientType must not be null");
        Objects.requireNonNull(issuedAt, "issuedAt must not be null");
        Objects.requireNonNull(expiresAt, "expiresAt must not be null");
    }

    /**
     * Creates a server-side refresh token session for one issued login token pair.
     *
     * @param userId local Memento Med user identifier
     * @param tokens issued login tokens
     * @param principal verified login principal
     * @param clientType client surface that owns this refresh token
     * @param deviceId optional client device identifier
     * @param deviceName optional human-readable client device name
     * @return refresh token session ready to persist
     */
    public static RefreshTokenSession issue(
            Long userId,
            IssuedLoginTokens tokens,
            SocialLoginPrincipal principal,
            IdentityClientType clientType,
            String deviceName
    ) {
        Objects.requireNonNull(tokens, "tokens must not be null");
        Objects.requireNonNull(principal, "principal must not be null");
        return new RefreshTokenSession(
                null,
                userId,
                tokens.refreshTokenId(),
                tokens.refreshTokenId(),
                tokens.refreshTokenHash(),
                principal.provider(),
                principal.sandbox(),
                clientType,
                tokens.deviceId(),
                normalizeBlankToNull(deviceName),
                tokens.issuedAt(),
                tokens.refreshTokenExpiresAt(),
                null,
                null,
                null,
                null
        );
    }

    /**
     * Creates the replacement session produced by refresh token rotation.
     *
     * @param currentSession refresh token session being rotated
     * @param tokens newly issued token pair
     * @return replacement refresh token session in the same token family
     */
    public static RefreshTokenSession rotateFrom(
            RefreshTokenSession currentSession,
            IssuedLoginTokens tokens
    ) {
        Objects.requireNonNull(currentSession, "currentSession must not be null");
        Objects.requireNonNull(tokens, "tokens must not be null");
        return new RefreshTokenSession(
                null,
                currentSession.userId(),
                tokens.refreshTokenId(),
                currentSession.tokenFamilyId(),
                tokens.refreshTokenHash(),
                currentSession.loginProvider(),
                currentSession.sandbox(),
                currentSession.clientType(),
                currentSession.deviceId(),
                currentSession.deviceName(),
                tokens.issuedAt(),
                tokens.refreshTokenExpiresAt(),
                null,
                null,
                null,
                null
        );
    }

    /**
     * Determines whether this refresh token can still rotate its session.
     *
     * @param now current server time
     * @return true when the token is active and unexpired
     */
    public boolean activeAt(Instant now) {
        Objects.requireNonNull(now, "now must not be null");
        return revokedAt == null && expiresAt.isAfter(now);
    }

    private static String normalizeBlankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
