package com.sherwinzeng.mementomed.identity.application.auth.binding;

import java.time.Instant;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sherwinzeng.mementomed.identity.application.auth.SocialLoginException;
import com.sherwinzeng.mementomed.identity.application.auth.session.AuthenticatedSessionApplicationService;
import com.sherwinzeng.mementomed.identity.domain.auth.IssuedLoginTokens;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialAccount;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialAccountRepository;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginPrincipal;
import com.sherwinzeng.mementomed.identity.domain.phone.PhoneCredential;
import com.sherwinzeng.mementomed.identity.domain.phone.PhoneCredentialRepository;
import com.sherwinzeng.mementomed.identity.domain.phone.ProtectedPhoneNumber;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUser;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUserRepository;
import com.sherwinzeng.mementomed.identity.domain.user.PublicUserIdGenerator;

/**
 * Transaction boundary that resolves one canonical user and binds verified login identities.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Service
public class SocialPhoneBindingTransactionService {
    private final IdentityUserRepository identityUserRepository;
    private final PhoneCredentialRepository phoneCredentialRepository;
    private final SocialAccountRepository socialAccountRepository;
    private final AuthenticatedSessionApplicationService authenticatedSessionService;
    private final PublicUserIdGenerator publicUserIdGenerator;

    @Autowired
    public SocialPhoneBindingTransactionService(
            IdentityUserRepository identityUserRepository,
            PhoneCredentialRepository phoneCredentialRepository,
            SocialAccountRepository socialAccountRepository,
            AuthenticatedSessionApplicationService authenticatedSessionService,
            PublicUserIdGenerator publicUserIdGenerator
    ) {
        this.identityUserRepository = Objects.requireNonNull(identityUserRepository, "identityUserRepository must not be null");
        this.phoneCredentialRepository = Objects.requireNonNull(phoneCredentialRepository, "phoneCredentialRepository must not be null");
        this.socialAccountRepository = Objects.requireNonNull(socialAccountRepository, "socialAccountRepository must not be null");
        this.authenticatedSessionService = Objects.requireNonNull(
                authenticatedSessionService,
                "authenticatedSessionService must not be null"
        );
        this.publicUserIdGenerator = Objects.requireNonNull(publicUserIdGenerator, "publicUserIdGenerator must not be null");
    }

    /**
     * Resolves or creates the canonical user and attaches both verified credentials atomically.
     *
     * @param challenge consumed social binding challenge
     * @param protectedPhoneNumber encrypted and hashed phone number
     * @param loginTime successful verification time
     * @return canonical account and issued tokens
     */
    @Transactional(rollbackFor = Exception.class)
    public SocialPhoneBindingTransactionResult complete(
            SocialBindingChallenge challenge,
            ProtectedPhoneNumber protectedPhoneNumber,
            Instant loginTime
    ) {
        Objects.requireNonNull(challenge, "challenge must not be null");
        Objects.requireNonNull(protectedPhoneNumber, "protectedPhoneNumber must not be null");
        Objects.requireNonNull(loginTime, "loginTime must not be null");

        SocialLoginPrincipal principal = toPrincipal(challenge);
        PhoneCredential phoneCredential = phoneCredentialRepository
                .findByPhoneNumberHash(protectedPhoneNumber.phoneNumberHash())
                .orElse(null);
        ResolvedUser resolvedUser = resolveCanonicalUser(challenge, principal, phoneCredential, loginTime);
        IdentityUser user = requireEnabled(resolvedUser.user());

        if (phoneCredential == null) {
            phoneCredentialRepository.save(PhoneCredential.bind(user.id(), protectedPhoneNumber, loginTime));
        } else {
            phoneCredentialRepository.save(phoneCredential.markLoggedIn(loginTime));
        }

        SocialAccount socialAccount = socialAccountRepository.findByProviderIdentityHash(
                challenge.provider(),
                challenge.protectedIdentity().providerUserIdHash(),
                challenge.sandbox()
        ).orElse(null);
        if (socialAccount != null && !socialAccount.userId().equals(user.id())) {
            throw new SocialLoginException(
                    "SOCIAL_ACCOUNT_CONFLICT",
                    "The verified social identity belongs to another Memento Med account."
            );
        }
        if (socialAccount == null) {
            socialAccountRepository.save(SocialAccount.bind(
                    user.id(),
                    principal,
                    challenge.protectedIdentity(),
                    loginTime
            ));
        } else {
            socialAccountRepository.save(socialAccount.markLoggedIn(loginTime));
        }

        IdentityUser savedUser = identityUserRepository.save(user.markLoggedIn(loginTime));
        IssuedLoginTokens tokens = authenticatedSessionService.issue(
                savedUser,
                principal,
                challenge.clientType(),
                challenge.deviceId(),
                challenge.deviceName(),
                loginTime
        );
        return new SocialPhoneBindingTransactionResult(principal, savedUser, resolvedUser.newUser(), tokens);
    }

    private ResolvedUser resolveCanonicalUser(
            SocialBindingChallenge challenge,
            SocialLoginPrincipal principal,
            PhoneCredential phoneCredential,
            Instant loginTime
    ) {
        if (phoneCredential != null) {
            if (challenge.existingUserId() != null
                    && !challenge.existingUserId().equals(phoneCredential.userId())) {
                throw new SocialLoginException(
                        "ACCOUNT_MERGE_REQUIRED",
                        "The verified phone and social identities currently belong to different accounts."
                );
            }
            return new ResolvedUser(requireUser(phoneCredential.userId()), false);
        }
        if (challenge.existingUserId() != null) {
            return new ResolvedUser(requireUser(challenge.existingUserId()), false);
        }
        IdentityUser newUser = identityUserRepository.save(IdentityUser.registerFrom(
                principal,
                publicUserIdGenerator.generate(),
                loginTime
        ));
        return new ResolvedUser(newUser, true);
    }

    private IdentityUser requireUser(Long userId) {
        return identityUserRepository.findById(userId)
                .orElseThrow(() -> new SocialLoginException(
                        "LOCAL_IDENTITY_MISSING",
                        "Login credential points to a missing local Memento Med user."
                ));
    }

    private IdentityUser requireEnabled(IdentityUser user) {
        if (!user.accountStatus().canIssueLoginTokens()) {
            throw new SocialLoginException(
                    "LOCAL_IDENTITY_DISABLED",
                    "Local Memento Med user cannot receive login tokens."
            );
        }
        return user;
    }

    private SocialLoginPrincipal toPrincipal(SocialBindingChallenge challenge) {
        return new SocialLoginPrincipal(
                challenge.provider(),
                challenge.protectedIdentity().providerUserIdHash(),
                challenge.sandbox(),
                0L,
                0L,
                challenge.providerDisplayName(),
                challenge.providerAvatarUrl()
        );
    }

    private record ResolvedUser(IdentityUser user, boolean newUser) {
    }
}
