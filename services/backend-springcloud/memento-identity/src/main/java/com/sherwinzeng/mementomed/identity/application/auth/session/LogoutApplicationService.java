package com.sherwinzeng.mementomed.identity.application.auth.session;

import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.sherwinzeng.mementomed.identity.domain.auth.RefreshTokenRepository;
import com.sherwinzeng.mementomed.identity.domain.auth.RefreshTokenSession;

/**
 * Application service for current-device logout and refresh token revocation.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Service
public class LogoutApplicationService {
    private static final String USER_LOGOUT_REASON = "USER_LOGOUT";

    private final RefreshTokenRepository refreshTokenRepository;
    private final ActiveAccessSessionRegistry activeSessionRegistry;

    @Autowired
    public LogoutApplicationService(
            RefreshTokenRepository refreshTokenRepository,
            ActiveAccessSessionRegistry activeSessionRegistry
    ) {
        this.refreshTokenRepository = Objects.requireNonNull(refreshTokenRepository, "refreshTokenRepository must not be null");
        this.activeSessionRegistry = Objects.requireNonNull(
                activeSessionRegistry,
                "activeSessionRegistry must not be null"
        );
    }

    /**
     * Revokes the current refresh token for a logout request.
     *
     * <p>Logout is intentionally idempotent. Expired, missing, or already revoked refresh tokens still
     * return an accepted result so the client can safely clear local credentials.</p>
     *
     * @param command logout command
     * @return logout result
     */
    @Transactional
    public LogoutResult logout(LogoutCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        if (!StringUtils.hasText(command.refreshToken())) {
            return LogoutResult.accepted(false, command.logoutScope());
        }
        String tokenHash = RefreshTokenDigest.sha256(command.refreshToken().trim());
        RefreshTokenSession session = refreshTokenRepository.findByTokenHash(tokenHash).orElse(null);
        boolean revoked;
        if (session != null && StringUtils.hasText(session.deviceId())) {
            revoked = refreshTokenRepository.revokeActiveByUserIdAndDeviceId(
                    session.userId(),
                    session.deviceId(),
                    USER_LOGOUT_REASON
            ) > 0;
            activeSessionRegistry.revokeDevice(session.deviceId());
        } else {
            revoked = refreshTokenRepository.revokeByTokenHash(tokenHash, USER_LOGOUT_REASON);
        }
        return LogoutResult.accepted(revoked, command.logoutScope());
    }
}
