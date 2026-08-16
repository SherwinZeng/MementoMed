package com.sherwinzeng.mementomed.identity.application.auth.social;

import java.time.Instant;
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
import com.sherwinzeng.mementomed.identity.domain.phone.PhoneCredentialRepository;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUser;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUserRepository;

/**
 * Applies one canonical account policy to every externally verified social identity.
 *
 * <p>The provider adapter owns cryptographic verification. This application service owns local
 * account lookup, mandatory phone binding, and Memento Med session issuance.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Service
public class VerifiedSocialLoginApplicationService {
    private final IdentityUserRepository identityUserRepository;
    private final SocialAccountRepository socialAccountRepository;
    private final AuthenticatedSessionApplicationService authenticatedSessionService;
    private final SocialIdentityProtector socialIdentityProtector;
    private final PhoneCredentialRepository phoneCredentialRepository;
    private final SocialBindingTicketStore socialBindingTicketStore;
    private final SocialBindingTicketProperties socialBindingTicketProperties;

    @Autowired
    public VerifiedSocialLoginApplicationService(
            IdentityUserRepository identityUserRepository,
            SocialAccountRepository socialAccountRepository,
            AuthenticatedSessionApplicationService authenticatedSessionService,
            SocialIdentityProtector socialIdentityProtector,
            PhoneCredentialRepository phoneCredentialRepository,
            SocialBindingTicketStore socialBindingTicketStore,
            SocialBindingTicketProperties socialBindingTicketProperties
    ) {
        this.identityUserRepository = Objects.requireNonNull(identityUserRepository, "identityUserRepository must not be null");
        this.socialAccountRepository = Objects.requireNonNull(socialAccountRepository, "socialAccountRepository must not be null");
        this.authenticatedSessionService = Objects.requireNonNull(
                authenticatedSessionService,
                "authenticatedSessionService must not be null"
        );
        this.socialIdentityProtector = Objects.requireNonNull(socialIdentityProtector, "socialIdentityProtector must not be null");
        this.phoneCredentialRepository = Objects.requireNonNull(phoneCredentialRepository, "phoneCredentialRepository must not be null");
        this.socialBindingTicketStore = Objects.requireNonNull(socialBindingTicketStore, "socialBindingTicketStore must not be null");
        this.socialBindingTicketProperties = Objects.requireNonNull(
                socialBindingTicketProperties,
                "socialBindingTicketProperties must not be null"
        );
    }

    /**
     * Resolves a verified provider identity into a local session or phone-binding challenge.
     *
     * @param principal cryptographically verified provider identity
     * @param command client installation context
     * @return provider-neutral login result
     */
    @Transactional
    public VerifiedSocialLoginResult login(
            SocialLoginPrincipal principal,
            VerifiedSocialLoginCommand command
    ) {
        Objects.requireNonNull(principal, "principal must not be null");
        Objects.requireNonNull(command, "command must not be null");
        Instant loginTime = Instant.now();
        ProtectedSocialIdentity protectedIdentity = socialIdentityProtector.protect(principal);
        SocialAccount socialAccount = socialAccountRepository.findByProviderIdentityHash(
                principal.provider(),
                protectedIdentity.providerUserIdHash(),
                principal.sandbox()
        ).orElse(null);
        if (socialAccount == null) {
            return phoneBindingRequired(principal, protectedIdentity, command, null);
        }
        if (!phoneCredentialRepository.existsByUserId(socialAccount.userId())) {
            return phoneBindingRequired(principal, protectedIdentity, command, socialAccount.userId());
        }

        IdentityUser user = requireEnabledUser(socialAccount.userId());
        IdentityUser savedUser = identityUserRepository.save(user.markLoggedIn(loginTime));
        socialAccountRepository.save(socialAccount.markLoggedIn(loginTime));
        IssuedLoginTokens tokens = authenticatedSessionService.issue(
                savedUser,
                principal,
                command.clientType(),
                command.installationId(),
                command.deviceName(),
                loginTime
        );
        return VerifiedSocialLoginResult.authenticated(principal, savedUser, false, tokens);
    }

    private VerifiedSocialLoginResult phoneBindingRequired(
            SocialLoginPrincipal principal,
            ProtectedSocialIdentity protectedIdentity,
            VerifiedSocialLoginCommand command,
            Long existingUserId
    ) {
        SocialBindingChallenge challenge = new SocialBindingChallenge(
                principal.provider(),
                protectedIdentity,
                principal.sandbox(),
                principal.providerDisplayName(),
                principal.providerAvatarUrl(),
                command.clientType(),
                command.installationId(),
                command.deviceName(),
                existingUserId
        );
        IssuedSocialBindingTicket ticket = socialBindingTicketStore.issue(
                challenge,
                socialBindingTicketProperties.getTicketTtl()
        );
        return VerifiedSocialLoginResult.phoneBindingRequired(principal, ticket);
    }

    private IdentityUser requireEnabledUser(Long userId) {
        IdentityUser user = identityUserRepository.findById(userId)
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
        return user;
    }
}
