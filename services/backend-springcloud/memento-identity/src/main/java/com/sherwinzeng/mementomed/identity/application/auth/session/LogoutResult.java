package com.sherwinzeng.mementomed.identity.application.auth.session;

/**
 * Result of a logout request.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param logoutAccepted whether the identity service accepted the logout request
 * @param refreshTokenRevoked whether an active refresh token was revoked
 * @param logoutScope logout scope applied by the identity service
 */
public record LogoutResult(
        boolean logoutAccepted,
        boolean refreshTokenRevoked,
        LogoutScope logoutScope
) {
    /**
     * Creates a successful logout result.
     *
     * @param refreshTokenRevoked whether an active refresh token was revoked
     * @param logoutScope logout scope applied by the identity service
     * @return logout result
     */
    public static LogoutResult accepted(boolean refreshTokenRevoked, LogoutScope logoutScope) {
        return new LogoutResult(true, refreshTokenRevoked, logoutScope);
    }
}
