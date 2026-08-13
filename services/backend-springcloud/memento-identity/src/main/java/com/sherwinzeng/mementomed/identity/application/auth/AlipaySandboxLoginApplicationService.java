package com.sherwinzeng.mementomed.identity.application.auth;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sherwinzeng.mementomed.identity.domain.auth.IssuedLoginTokens;
import com.sherwinzeng.mementomed.identity.domain.auth.RefreshTokenRepository;
import com.sherwinzeng.mementomed.identity.domain.auth.RefreshTokenSession;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialAccount;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialAccountRepository;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginPrincipal;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUser;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUserRepository;

/**
 * Application service for verifying Alipay sandbox login identities.
 *
 * <p>This use case turns a verified Alipay identity into a local Memento Med login session. Provider
 * tokens are not returned to clients. The client receives Memento Med tokens only.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Service
public class AlipaySandboxLoginApplicationService {
    private final AlipayOAuthGateway alipayOAuthGateway;
    private final IdentityUserRepository identityUserRepository;
    private final SocialAccountRepository socialAccountRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final LoginTokenIssuer loginTokenIssuer;

    @Autowired
    public AlipaySandboxLoginApplicationService(
            AlipayOAuthGateway alipayOAuthGateway,
            IdentityUserRepository identityUserRepository,
            SocialAccountRepository socialAccountRepository,
            RefreshTokenRepository refreshTokenRepository,
            LoginTokenIssuer loginTokenIssuer
    ) {
        this.alipayOAuthGateway = alipayOAuthGateway;
        this.identityUserRepository = identityUserRepository;
        this.socialAccountRepository = socialAccountRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.loginTokenIssuer = loginTokenIssuer;
    }

    /**
     * Verifies an Alipay sandbox authorization code and issues Memento Med login tokens.
     *
     * @param command sandbox login command
     * @return authenticated login result with Memento Med tokens
     */
    @Transactional
    public AlipaySandboxLoginResult login(AlipaySandboxLoginCommand command) {
        SocialLoginPrincipal principal = alipayOAuthGateway.exchangeAuthorizationCode(command.authorizationCode());
        Instant loginTime = Instant.now();
        LoginIdentity loginIdentity = loadOrCreateLocalIdentity(principal, loginTime);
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
        return AlipaySandboxLoginResult.authenticated(
                principal,
                loginIdentity.user(),
                loginIdentity.newUser(),
                tokens
        );
    }

    private LoginIdentity loadOrCreateLocalIdentity(SocialLoginPrincipal principal, Instant loginTime) {
        return socialAccountRepository.findByProviderIdentity(
                        principal.provider(),
                        principal.providerUserId(),
                        principal.sandbox()
                )
                .map(socialAccount -> loginExistingUser(socialAccount, loginTime))
                .orElseGet(() -> createUserAndBinding(principal, loginTime));
    }

    private LoginIdentity loginExistingUser(SocialAccount socialAccount, Instant loginTime) {
        IdentityUser user = identityUserRepository.findById(socialAccount.userId())
                .orElseThrow(() -> new SocialLoginException(
                        "LOCAL_IDENTITY_MISSING",
                        "Social account binding points to a missing local Memento Med user."
                ));
        if (!user.accountStatus().canIssueLoginTokens()) {
            throw new SocialLoginException(
                    "LOCAL_IDENTITY_DISABLED",
                    "Local Memento Med user cannot receive login tokens."
            );
        }
        IdentityUser savedUser = identityUserRepository.save(user.markLoggedIn(loginTime));
        socialAccountRepository.save(socialAccount.markLoggedIn(loginTime));
        return new LoginIdentity(savedUser, false);
    }

    private LoginIdentity createUserAndBinding(SocialLoginPrincipal principal, Instant loginTime) {
        IdentityUser savedUser = identityUserRepository.save(IdentityUser.registerFrom(principal, loginTime));
        socialAccountRepository.save(SocialAccount.bind(savedUser.id(), principal, loginTime));
        return new LoginIdentity(savedUser, true);
    }

    private record LoginIdentity(IdentityUser user, boolean newUser) {
    }
}
