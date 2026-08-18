package com.sherwinzeng.mementomed.identity.application.auth.session;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.sherwinzeng.mementomed.identity.application.auth.LoginTokenIssuer;
import com.sherwinzeng.mementomed.identity.domain.auth.IssuedLoginTokens;
import com.sherwinzeng.mementomed.identity.domain.auth.IdentityClientType;
import com.sherwinzeng.mementomed.identity.domain.auth.RefreshTokenRepository;
import com.sherwinzeng.mementomed.identity.domain.auth.RefreshTokenSession;
import com.sherwinzeng.mementomed.identity.domain.device.DeviceStatus;
import com.sherwinzeng.mementomed.identity.domain.device.IdentityDevice;
import com.sherwinzeng.mementomed.identity.domain.device.IdentityDeviceRepository;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityAccountStatus;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUser;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUserRepository;

/**
 * Application service for one-time refresh token rotation and replay detection.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Service
public class TokenRefreshApplicationService {
    private static final String REPLAY_REVOKE_REASON = "TOKEN_REUSE_DETECTED";

    private final RefreshTokenRepository refreshTokenRepository;
    private final IdentityUserRepository identityUserRepository;
    private final LoginTokenIssuer loginTokenIssuer;
    private final IdentityDeviceRepository identityDeviceRepository;
    private final ActiveAccessSessionRegistry activeSessionRegistry;

    @Autowired
    public TokenRefreshApplicationService(
            RefreshTokenRepository refreshTokenRepository,
            IdentityUserRepository identityUserRepository,
            LoginTokenIssuer loginTokenIssuer,
            IdentityDeviceRepository identityDeviceRepository,
            ActiveAccessSessionRegistry activeSessionRegistry
    ) {
        this.refreshTokenRepository = Objects.requireNonNull(
                refreshTokenRepository,
                "refreshTokenRepository must not be null"
        );
        this.identityUserRepository = Objects.requireNonNull(
                identityUserRepository,
                "identityUserRepository must not be null"
        );
        this.loginTokenIssuer = Objects.requireNonNull(loginTokenIssuer, "loginTokenIssuer must not be null");
        this.identityDeviceRepository = Objects.requireNonNull(
                identityDeviceRepository,
                "identityDeviceRepository must not be null"
        );
        this.activeSessionRegistry = Objects.requireNonNull(
                activeSessionRegistry,
                "activeSessionRegistry must not be null"
        );
    }

    /**
     * Consumes an active refresh token once and returns its replacement token pair.
     *
     * @param command refresh token rotation command
     * @return newly issued token pair
     */
    @Transactional(noRollbackFor = TokenRefreshException.class)
    public TokenRefreshResult refresh(TokenRefreshCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        String rawRefreshToken = normalizeRequiredToken(command.refreshToken());
        String tokenHash = RefreshTokenDigest.sha256(rawRefreshToken);
        Instant refreshTime = Instant.now();
        RefreshTokenSession currentSession = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(this::invalidRefreshToken);
        validateClientBoundary(currentSession);

        if (currentSession.revokedAt() != null) {
            handleRevokedToken(currentSession);
        }
        if (!currentSession.expiresAt().isAfter(refreshTime)) {
            throw new TokenRefreshException(
                    "REFRESH_TOKEN_EXPIRED",
                    "identity.auth.refresh-token.expired"
            );
        }
        validateDeviceBinding(currentSession, command.deviceId());
        IdentityDevice device = requireActiveDevice(currentSession);

        IdentityUser user = identityUserRepository.findById(currentSession.userId())
                .orElseThrow(this::invalidRefreshToken);
        if (user.accountStatus() != IdentityAccountStatus.ENABLED) {
            throw new TokenRefreshException(
                    "IDENTITY_ACCOUNT_DISABLED",
                    "identity.auth.refresh-token.account-disabled"
            );
        }

        IssuedLoginTokens tokens = loginTokenIssuer.renew(user, currentSession, refreshTime);
        if (!refreshTokenRepository.rotateActiveToken(
                tokenHash,
                tokens.refreshTokenId(),
                refreshTime
        )) {
            refreshTokenRepository.revokeActiveTokenFamily(
                    currentSession.tokenFamilyId(),
                    REPLAY_REVOKE_REASON
            );
            activeSessionRegistry.revokeDevice(currentSession.deviceId());
            throw reusedRefreshToken();
        }
        refreshTokenRepository.save(RefreshTokenSession.rotateFrom(currentSession, tokens));
        identityDeviceRepository.save(device.touch(refreshTime));
        activeSessionRegistry.activate(
                tokens.refreshTokenId(),
                tokens.deviceId(),
                Duration.between(refreshTime, tokens.accessTokenExpiresAt()),
                Duration.between(refreshTime, tokens.refreshTokenExpiresAt())
        );
        return new TokenRefreshResult(tokens);
    }

    private void validateClientBoundary(RefreshTokenSession currentSession) {
        if (currentSession.clientType() == IdentityClientType.ADMIN) {
            throw new TokenRefreshException(
                    "ADMIN_REFRESH_GATEWAY_REQUIRED",
                    "identity.auth.refresh-token.admin-gateway-required"
            );
        }
    }

    private String normalizeRequiredToken(String refreshToken) {
        if (!StringUtils.hasText(refreshToken)) {
            throw new TokenRefreshException(
                    "REFRESH_TOKEN_REQUIRED",
                    "identity.auth.refresh-token.required"
            );
        }
        return refreshToken.trim();
    }

    private void handleRevokedToken(RefreshTokenSession currentSession) {
        if (currentSession.replacedByTokenId() != null) {
            refreshTokenRepository.revokeActiveTokenFamily(
                    currentSession.tokenFamilyId(),
                    REPLAY_REVOKE_REASON
            );
            if (StringUtils.hasText(currentSession.deviceId())) {
                activeSessionRegistry.revokeDevice(currentSession.deviceId());
            }
            throw reusedRefreshToken();
        }
        throw invalidRefreshToken();
    }

    private IdentityDevice requireActiveDevice(RefreshTokenSession session) {
        if (!StringUtils.hasText(session.deviceId())) {
            throw invalidRefreshToken();
        }
        return identityDeviceRepository.findByPublicDeviceId(session.deviceId())
                .filter(device -> device.userId().equals(session.userId()))
                .filter(device -> device.deviceStatus() == DeviceStatus.ACTIVE)
                .orElseThrow(this::invalidRefreshToken);
    }

    private void validateDeviceBinding(RefreshTokenSession session, String requestedDeviceId) {
        if (session.deviceId() == null) {
            return;
        }
        if (!StringUtils.hasText(requestedDeviceId)
                || !session.deviceId().equals(requestedDeviceId.trim())) {
            throw new TokenRefreshException(
                    "REFRESH_TOKEN_DEVICE_MISMATCH",
                    "identity.auth.refresh-token.device-mismatch"
            );
        }
    }

    private TokenRefreshException invalidRefreshToken() {
        return new TokenRefreshException(
                "REFRESH_TOKEN_INVALID",
                "identity.auth.refresh-token.invalid"
        );
    }

    private TokenRefreshException reusedRefreshToken() {
        return new TokenRefreshException(
                "REFRESH_TOKEN_REUSED",
                "identity.auth.refresh-token.reused"
        );
    }
}
