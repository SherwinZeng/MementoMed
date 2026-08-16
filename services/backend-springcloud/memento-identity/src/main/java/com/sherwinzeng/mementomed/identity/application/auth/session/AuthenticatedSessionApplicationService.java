package com.sherwinzeng.mementomed.identity.application.auth.session;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sherwinzeng.mementomed.identity.application.auth.LoginTokenIssuer;
import com.sherwinzeng.mementomed.identity.application.device.IdentityDeviceRegistrationService;
import com.sherwinzeng.mementomed.identity.domain.auth.IdentityClientType;
import com.sherwinzeng.mementomed.identity.domain.auth.IssuedLoginTokens;
import com.sherwinzeng.mementomed.identity.domain.auth.RefreshTokenRepository;
import com.sherwinzeng.mementomed.identity.domain.auth.RefreshTokenSession;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginPrincipal;
import com.sherwinzeng.mementomed.identity.domain.device.IdentityDevice;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUser;

/**
 * Issues one device-bound login session after an authentication method succeeds.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Service
public class AuthenticatedSessionApplicationService {
    private final IdentityDeviceRegistrationService deviceRegistrationService;
    private final LoginTokenIssuer loginTokenIssuer;
    private final RefreshTokenRepository refreshTokenRepository;
    private final ActiveAccessSessionRegistry activeSessionRegistry;

    @Autowired
    public AuthenticatedSessionApplicationService(
            IdentityDeviceRegistrationService deviceRegistrationService,
            LoginTokenIssuer loginTokenIssuer,
            RefreshTokenRepository refreshTokenRepository,
            ActiveAccessSessionRegistry activeSessionRegistry
    ) {
        this.deviceRegistrationService = Objects.requireNonNull(
                deviceRegistrationService,
                "deviceRegistrationService must not be null"
        );
        this.loginTokenIssuer = Objects.requireNonNull(loginTokenIssuer, "loginTokenIssuer must not be null");
        this.refreshTokenRepository = Objects.requireNonNull(
                refreshTokenRepository,
                "refreshTokenRepository must not be null"
        );
        this.activeSessionRegistry = Objects.requireNonNull(
                activeSessionRegistry,
                "activeSessionRegistry must not be null"
        );
    }

    /** Registers the installation and creates its device-bound token pair. */
    public IssuedLoginTokens issue(
            IdentityUser user,
            SocialLoginPrincipal principal,
            IdentityClientType clientType,
            String installationId,
            String deviceName,
            Instant issuedAt
    ) {
        IdentityDevice device = deviceRegistrationService.register(
                user.id(), installationId, deviceName, clientType, issuedAt
        );
        IssuedLoginTokens tokens = loginTokenIssuer.issue(
                user, principal, clientType, device.publicDeviceId(), issuedAt
        );
        refreshTokenRepository.save(RefreshTokenSession.issue(
                user.id(), tokens, principal, clientType, device.deviceName()
        ));
        activeSessionRegistry.activate(
                tokens.refreshTokenId(),
                device.publicDeviceId(),
                Duration.between(issuedAt, tokens.accessTokenExpiresAt()),
                Duration.between(issuedAt, tokens.refreshTokenExpiresAt())
        );
        return tokens;
    }
}
