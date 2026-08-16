package com.sherwinzeng.mementomed.identity.application.auth.dev;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sherwinzeng.mementomed.identity.application.auth.SocialIdentityProtector;
import com.sherwinzeng.mementomed.identity.application.auth.SocialLoginException;
import com.sherwinzeng.mementomed.identity.application.auth.binding.IssuedSocialBindingTicket;
import com.sherwinzeng.mementomed.identity.application.auth.binding.SocialBindingChallenge;
import com.sherwinzeng.mementomed.identity.application.auth.binding.SocialBindingTicketProperties;
import com.sherwinzeng.mementomed.identity.application.auth.binding.SocialBindingTicketStore;
import com.sherwinzeng.mementomed.identity.application.auth.session.AuthenticatedSessionApplicationService;
import com.sherwinzeng.mementomed.identity.domain.auth.IssuedLoginTokens;
import com.sherwinzeng.mementomed.identity.domain.auth.ProtectedSocialIdentity;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialAccount;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialAccountRepository;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginPrincipal;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginProvider;
import com.sherwinzeng.mementomed.identity.domain.phone.PhoneCredentialRepository;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUser;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUserRepository;

/**
 * Simulates verified provider identities while preserving the production account-linking rules.
 *
 * <p>This service exists only for local integration before provider SDK credentials are available.
 * It never bypasses mandatory phone verification for a new external identity.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Service
public class DevSocialLoginApplicationService {
    private final DevLoginProperties devLoginProperties;
    private final DevelopmentSocialPrincipalFactory developmentSocialPrincipalFactory;
    private final IdentityUserRepository identityUserRepository;
    private final SocialAccountRepository socialAccountRepository;
    private final PhoneCredentialRepository phoneCredentialRepository;
    private final AuthenticatedSessionApplicationService authenticatedSessionService;
    private final SocialIdentityProtector socialIdentityProtector;
    private final SocialBindingTicketStore socialBindingTicketStore;
    private final SocialBindingTicketProperties socialBindingTicketProperties;

    /**
     * Creates the development social login application service.
     */
    @Autowired
    public DevSocialLoginApplicationService(
            DevLoginProperties devLoginProperties,
            DevelopmentSocialPrincipalFactory developmentSocialPrincipalFactory,
            IdentityUserRepository identityUserRepository,
            SocialAccountRepository socialAccountRepository,
            PhoneCredentialRepository phoneCredentialRepository,
            AuthenticatedSessionApplicationService authenticatedSessionService,
            SocialIdentityProtector socialIdentityProtector,
            SocialBindingTicketStore socialBindingTicketStore,
            SocialBindingTicketProperties socialBindingTicketProperties
    ) {
        this.devLoginProperties = Objects.requireNonNull(devLoginProperties, "devLoginProperties must not be null");
        this.developmentSocialPrincipalFactory = Objects.requireNonNull(
                developmentSocialPrincipalFactory,
                "developmentSocialPrincipalFactory must not be null"
        );
        this.identityUserRepository = Objects.requireNonNull(identityUserRepository, "identityUserRepository must not be null");
        this.socialAccountRepository = Objects.requireNonNull(socialAccountRepository, "socialAccountRepository must not be null");
        this.phoneCredentialRepository = Objects.requireNonNull(phoneCredentialRepository, "phoneCredentialRepository must not be null");
        this.authenticatedSessionService = Objects.requireNonNull(
                authenticatedSessionService,
                "authenticatedSessionService must not be null"
        );
        this.socialIdentityProtector = Objects.requireNonNull(socialIdentityProtector, "socialIdentityProtector must not be null");
        this.socialBindingTicketStore = Objects.requireNonNull(socialBindingTicketStore, "socialBindingTicketStore must not be null");
        this.socialBindingTicketProperties = Objects.requireNonNull(
                socialBindingTicketProperties,
                "socialBindingTicketProperties must not be null"
        );
    }

    /**
     * Resolves a simulated provider identity or requests verified phone binding.
     *
     * @param command development social login command
     * @return authenticated or phone-binding-required result
     */
    @Transactional
    public DevSocialLoginResult login(DevSocialLoginCommand command) {
        validateEnabled();
        Instant loginTime = Instant.now();
        SocialLoginPrincipal principal = developmentSocialPrincipalFactory.create(command.provider());
        ProtectedSocialIdentity protectedIdentity = socialIdentityProtector.protect(principal);
        SocialAccount socialAccount = socialAccountRepository.findByProviderIdentityHash(
                principal.provider(),
                protectedIdentity.providerUserIdHash(),
                true
        ).orElseGet(() -> resolveLegacyDevelopmentBinding(principal.provider()));
        if (socialAccount == null || !phoneCredentialRepository.existsByUserId(socialAccount.userId())) {
            return phoneBindingRequired(command, principal, protectedIdentity, socialAccount);
        }

        IdentityUser user = identityUserRepository.findById(socialAccount.userId())
                .orElseThrow(() -> new SocialLoginException(
                        "LOCAL_IDENTITY_MISSING",
                        "Development social binding points to a missing Memento Med user."
                ));
        if (!user.accountStatus().canIssueLoginTokens()) {
            throw new SocialLoginException("LOCAL_IDENTITY_DISABLED", "Local Memento Med user cannot receive login tokens.");
        }
        IdentityUser savedUser = identityUserRepository.save(user.markLoggedIn(loginTime));
        socialAccountRepository.save(socialAccount.markLoggedIn(loginTime));
        IssuedLoginTokens tokens = authenticatedSessionService.issue(
                savedUser,
                principal,
                command.clientType(),
                command.deviceId(),
                command.deviceName(),
                loginTime
        );
        return DevSocialLoginResult.authenticated(principal, savedUser, tokens);
    }

    private DevSocialLoginResult phoneBindingRequired(
            DevSocialLoginCommand command,
            SocialLoginPrincipal principal,
            ProtectedSocialIdentity protectedIdentity,
            SocialAccount socialAccount
    ) {
        SocialBindingChallenge challenge = new SocialBindingChallenge(
                principal.provider(),
                protectedIdentity,
                true,
                principal.providerDisplayName(),
                null,
                command.clientType(),
                command.deviceId(),
                command.deviceName(),
                socialAccount == null ? null : socialAccount.userId()
        );
        IssuedSocialBindingTicket ticket = socialBindingTicketStore.issue(
                challenge,
                socialBindingTicketProperties.getTicketTtl()
        );
        return DevSocialLoginResult.phoneBindingRequired(principal, ticket);
    }

    private SocialAccount resolveLegacyDevelopmentBinding(
            SocialLoginProvider provider
    ) {
        List<SocialAccount> legacyBindings = socialAccountRepository.findByProviderAndSandbox(provider, true);
        return legacyBindings.size() == 1 ? legacyBindings.get(0) : null;
    }

    private void validateEnabled() {
        if (!devLoginProperties.isEnabled()) {
            throw new SocialLoginException("DEV_LOGIN_DISABLED", "Development login is disabled.");
        }
    }
}
