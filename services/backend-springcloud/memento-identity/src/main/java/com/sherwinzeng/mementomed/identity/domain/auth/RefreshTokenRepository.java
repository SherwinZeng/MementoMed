package com.sherwinzeng.mementomed.identity.domain.auth;

/**
 * Repository port for server-side refresh token sessions.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface RefreshTokenRepository {
    /**
     * Persists one refresh token session.
     *
     * @param refreshTokenSession refresh token session
     * @return saved refresh token session
     */
    RefreshTokenSession save(RefreshTokenSession refreshTokenSession);

    /**
     * Revokes an active refresh token by its SHA-256 hash.
     *
     * @param tokenHash SHA-256 hash of the raw refresh token
     * @param revokeReason stable revocation reason
     * @return true when an active refresh token was revoked
     */
    boolean revokeByTokenHash(String tokenHash, String revokeReason);
}
