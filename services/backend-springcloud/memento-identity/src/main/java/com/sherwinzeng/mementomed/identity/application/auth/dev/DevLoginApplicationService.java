package com.sherwinzeng.mementomed.identity.application.auth.dev;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.sherwinzeng.mementomed.identity.application.auth.LoginTokenIssuer;
import com.sherwinzeng.mementomed.identity.application.auth.SocialLoginException;
import com.sherwinzeng.mementomed.identity.domain.auth.IssuedLoginTokens;
import com.sherwinzeng.mementomed.identity.domain.auth.RefreshTokenRepository;
import com.sherwinzeng.mementomed.identity.domain.auth.RefreshTokenSession;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginPrincipal;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginProvider;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUser;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUserRepository;

/**
 * Application service for issuing local development login sessions.
 *
 * <p>This use case is only for simulator and frontend integration. It does not bind external
 * provider identities and must stay disabled outside local development environments.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Service
public class DevLoginApplicationService {
    private final IdentityUserRepository identityUserRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final LoginTokenIssuer loginTokenIssuer;
    private final DevLoginProperties devLoginProperties;

    @Autowired
    public DevLoginApplicationService(
            IdentityUserRepository identityUserRepository,
            RefreshTokenRepository refreshTokenRepository,
            LoginTokenIssuer loginTokenIssuer,
            DevLoginProperties devLoginProperties
    ) {
        this.identityUserRepository = identityUserRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.loginTokenIssuer = loginTokenIssuer;
        this.devLoginProperties = devLoginProperties;
    }

    /**
     * Issues Memento Med tokens for a local development user.
     *
     * @param command development login command
     * @return authenticated development login result
     */
    @Transactional
    public DevLoginResult login(DevLoginCommand command) {
        validateEnabled();
        Instant loginTime = Instant.now();
        LoginIdentity loginIdentity = loadOrCreateDevelopmentUser(loginTime);
        SocialLoginPrincipal principal = new SocialLoginPrincipal(
                SocialLoginProvider.DEV,
                loginIdentity.user().publicUserId(),
                true,
                0,
                0
        );
        IssuedLoginTokens tokens = loginTokenIssuer.issue(
                loginIdentity.user(),
                principal,
                command.clientType(),
                loginTime
        );
        refreshTokenRepository.save(RefreshTokenSession.issue(
                loginIdentity.user().id(),
                tokens,
                command.clientType(),
                command.deviceId(),
                command.deviceName()
        ));
        return DevLoginResult.authenticated(principal, loginIdentity.user(), loginIdentity.newUser(), tokens);
    }

    private void validateEnabled() {
        if (!devLoginProperties.isEnabled()) {
            throw new SocialLoginException("DEV_LOGIN_DISABLED", "Development login is disabled.");
        }
        if (!StringUtils.hasText(devLoginProperties.getPublicUserId())) {
            throw new SocialLoginException(
                    "DEV_LOGIN_CONFIGURATION_INVALID",
                    "memento.identity.dev-login.public-user-id must not be blank."
            );
        }
        if (!StringUtils.hasText(devLoginProperties.getDisplayName())) {
            throw new SocialLoginException(
                    "DEV_LOGIN_CONFIGURATION_INVALID",
                    "memento.identity.dev-login.display-name must not be blank."
            );
        }
    }

    private LoginIdentity loadOrCreateDevelopmentUser(Instant loginTime) {
        return identityUserRepository.findByPublicUserId(devLoginProperties.getPublicUserId().trim())
                .map(user -> loginExistingDevelopmentUser(user, loginTime))
                .orElseGet(() -> createDevelopmentUser(loginTime));
    }

    private LoginIdentity loginExistingDevelopmentUser(IdentityUser user, Instant loginTime) {
        if (!user.accountStatus().canIssueLoginTokens()) {
            throw new SocialLoginException(
                    "LOCAL_IDENTITY_DISABLED",
                    "Local Memento Med development user cannot receive login tokens."
            );
        }
        return new LoginIdentity(identityUserRepository.save(user.markLoggedIn(loginTime)), false);
    }

    private LoginIdentity createDevelopmentUser(Instant loginTime) {
        IdentityUser savedUser = identityUserRepository.save(IdentityUser.registerDevelopmentUser(
                devLoginProperties.getPublicUserId(),
                devLoginProperties.getDisplayName(),
                loginTime
        ));
        return new LoginIdentity(savedUser, true);
    }

    private record LoginIdentity(IdentityUser user, boolean newUser) {
    }
}
