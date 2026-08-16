package com.sherwinzeng.mementomed.identity.domain.auth;

import java.time.Instant;
import java.util.Optional;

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
     * Finds one refresh token session by the SHA-256 hash of its raw token.
     *
     * @param tokenHash SHA-256 hash of the raw refresh token
     * @return refresh token session when found
     */
    Optional<RefreshTokenSession> findByTokenHash(String tokenHash);

    /**
     * Atomically rotates an active refresh token to its replacement token.
     *
     * @param tokenHash SHA-256 hash of the token being consumed
     * @param replacementTokenId identifier of the newly issued refresh token
     * @param usedAt server time when rotation occurred
     * @return true when the active token was consumed exactly once
     */
    boolean rotateActiveToken(String tokenHash, String replacementTokenId, Instant usedAt);

    /**
     * Revokes every active refresh token in one rotation family.
     *
     * @param tokenFamilyId stable refresh token family identifier
     * @param revokeReason stable revocation reason
     * @return number of active tokens revoked
     */
    int revokeActiveTokenFamily(String tokenFamilyId, String revokeReason);

    /**
     * Revokes an active refresh token by its SHA-256 hash.
     *
     * @param tokenHash SHA-256 hash of the raw refresh token
     * @param revokeReason stable revocation reason
     * @return true when an active refresh token was revoked
     */
    boolean revokeByTokenHash(String tokenHash, String revokeReason);

    /**
     * Revokes every active refresh session owned by one account device.
     *
     * @param userId local identity user identifier
     * @param deviceId public identity device identifier
     * @param revokeReason stable revocation reason
     * @return number of active sessions revoked
     */
    int revokeActiveByUserIdAndDeviceId(Long userId, String deviceId, String revokeReason);
}
