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
}
