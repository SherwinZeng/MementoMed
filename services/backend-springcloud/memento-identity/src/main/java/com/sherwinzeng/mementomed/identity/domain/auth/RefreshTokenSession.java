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
 * @param tokenHash SHA-256 hash of the refresh token value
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
        String tokenHash,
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
     * @param deviceId optional client device identifier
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
        Objects.requireNonNull(tokenHash, "tokenHash must not be null");
        Objects.requireNonNull(clientType, "clientType must not be null");
        Objects.requireNonNull(issuedAt, "issuedAt must not be null");
        Objects.requireNonNull(expiresAt, "expiresAt must not be null");
    }

    /**
     * Creates a server-side refresh token session for one issued login token pair.
     *
     * @param userId local Memento Med user identifier
     * @param tokens issued login tokens
     * @param clientType client surface that owns this refresh token
     * @param deviceId optional client device identifier
     * @param deviceName optional human-readable client device name
     * @return refresh token session ready to persist
     */
    public static RefreshTokenSession issue(
            Long userId,
            IssuedLoginTokens tokens,
            IdentityClientType clientType,
            String deviceId,
            String deviceName
    ) {
        Objects.requireNonNull(tokens, "tokens must not be null");
        return new RefreshTokenSession(
                null,
                userId,
                tokens.refreshTokenId(),
                tokens.refreshTokenHash(),
                clientType,
                normalizeBlankToNull(deviceId),
                normalizeBlankToNull(deviceName),
                tokens.issuedAt(),
                tokens.refreshTokenExpiresAt(),
                null,
                null,
                null,
                null
        );
    }

    private static String normalizeBlankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
