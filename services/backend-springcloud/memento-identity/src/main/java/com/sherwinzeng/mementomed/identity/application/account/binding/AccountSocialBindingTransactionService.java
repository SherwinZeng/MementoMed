package com.sherwinzeng.mementomed.identity.application.account.binding;

import java.time.Instant;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sherwinzeng.mementomed.identity.application.auth.SocialLoginException;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialAccount;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialAccountRepository;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginPrincipal;
import com.sherwinzeng.mementomed.identity.domain.phone.PhoneCredential;
import com.sherwinzeng.mementomed.identity.domain.phone.PhoneCredentialRepository;

/**
 * Transaction boundary for binding or replacing one social provider identity.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Service
public class AccountSocialBindingTransactionService {
    private final SocialAccountRepository socialAccountRepository;
    private final PhoneCredentialRepository phoneCredentialRepository;

    @Autowired
    public AccountSocialBindingTransactionService(
            SocialAccountRepository socialAccountRepository,
            PhoneCredentialRepository phoneCredentialRepository
    ) {
        this.socialAccountRepository = Objects.requireNonNull(
                socialAccountRepository,
                "socialAccountRepository must not be null"
        );
        this.phoneCredentialRepository = Objects.requireNonNull(
                phoneCredentialRepository,
                "phoneCredentialRepository must not be null"
        );
    }

    /**
     * Verifies current phone ownership and persists a provider binding atomically.
     *
     * @param challenge consumed account binding challenge
     * @param bindingTime successful binding time
     * @return completed binding result
     */
    @Transactional(rollbackFor = Exception.class)
    public AccountSocialBindingResult complete(
            AccountSocialBindingChallenge challenge,
            Instant bindingTime
    ) {
        Objects.requireNonNull(challenge, "challenge must not be null");
        Objects.requireNonNull(bindingTime, "bindingTime must not be null");
        requireCurrentPhone(challenge.userId(), challenge.currentPhoneNumberHash());

        SocialAccount identityOwner = socialAccountRepository.findByProviderIdentityHash(
                challenge.provider(),
                challenge.protectedIdentity().providerUserIdHash(),
                challenge.sandbox()
        ).orElse(null);
        if (identityOwner != null && !identityOwner.userId().equals(challenge.userId())) {
            throw new SocialLoginException(
                    "SOCIAL_ACCOUNT_CONFLICT",
                    "This provider account is already bound to another Memento Med account."
            );
        }

        SocialAccount currentBinding = socialAccountRepository.findByUserIdAndProvider(
                challenge.userId(),
                challenge.provider()
        ).orElse(null);
        if (currentBinding != null
                && currentBinding.providerUserIdHash().equals(challenge.protectedIdentity().providerUserIdHash())
                && currentBinding.sandbox() == challenge.sandbox()) {
            socialAccountRepository.save(currentBinding.markLoggedIn(bindingTime));
            return new AccountSocialBindingResult(challenge.provider(), challenge.operation(), false);
        }
        if (currentBinding != null) {
            socialAccountRepository.deactivate(currentBinding.id());
        }

        SocialLoginPrincipal principal = new SocialLoginPrincipal(
                challenge.provider(),
                challenge.protectedIdentity().providerUserIdHash(),
                challenge.sandbox(),
                0L,
                0L,
                challenge.providerDisplayName(),
                challenge.providerAvatarUrl()
        );
        socialAccountRepository.save(SocialAccount.bind(
                challenge.userId(),
                principal,
                challenge.protectedIdentity(),
                bindingTime
        ));
        return new AccountSocialBindingResult(challenge.provider(), challenge.operation(), true);
    }

    private void requireCurrentPhone(Long userId, String phoneNumberHash) {
        PhoneCredential credential = phoneCredentialRepository.findByUserId(userId)
                .orElseThrow(() -> new SocialLoginException(
                        "ACCOUNT_PHONE_VERIFICATION_FAILED",
                        "The current account phone is no longer available."
                ));
        if (!credential.verified() || !credential.phoneNumberHash().equals(phoneNumberHash)) {
            throw new SocialLoginException(
                    "ACCOUNT_PHONE_CHANGED",
                    "The current account phone changed after provider authorization."
            );
        }
    }
}
