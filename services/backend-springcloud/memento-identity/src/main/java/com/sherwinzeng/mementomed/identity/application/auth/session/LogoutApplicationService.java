package com.sherwinzeng.mementomed.identity.application.auth.session;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.sherwinzeng.mementomed.identity.domain.auth.RefreshTokenRepository;

/**
 * Application service for current-device logout and refresh token revocation.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Service
public class LogoutApplicationService {
    private static final String USER_LOGOUT_REASON = "USER_LOGOUT";

    private final RefreshTokenRepository refreshTokenRepository;

    @Autowired
    public LogoutApplicationService(RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = Objects.requireNonNull(refreshTokenRepository, "refreshTokenRepository must not be null");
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
        boolean revoked = refreshTokenRepository.revokeByTokenHash(
                sha256(command.refreshToken().trim()),
                USER_LOGOUT_REASON
        );
        return LogoutResult.accepted(revoked, command.logoutScope());
    }

    private String sha256(String token) {
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(messageDigest.digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 algorithm is not available.", ex);
        }
    }
}
