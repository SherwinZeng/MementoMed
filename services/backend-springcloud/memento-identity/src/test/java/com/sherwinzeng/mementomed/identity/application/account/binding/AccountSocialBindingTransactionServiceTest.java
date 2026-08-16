package com.sherwinzeng.mementomed.identity.application.account.binding;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.sherwinzeng.mementomed.identity.application.auth.SocialLoginException;
import com.sherwinzeng.mementomed.identity.domain.auth.ProtectedSocialIdentity;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialAccount;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialAccountRepository;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginProvider;
import com.sherwinzeng.mementomed.identity.domain.phone.PhoneCredential;
import com.sherwinzeng.mementomed.identity.domain.phone.PhoneCredentialRepository;

/**
 * Unit tests for authenticated social account binding replacement rules.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class AccountSocialBindingTransactionServiceTest {
    /** Ensures rebinding deactivates the old provider identity before persisting the replacement. */
    @Test
    void completeShouldReplaceExistingProviderBindingForCurrentPhoneOwner() {
        SocialAccountRepository socialRepository = mock(SocialAccountRepository.class);
        PhoneCredentialRepository phoneRepository = mock(PhoneCredentialRepository.class);
        Instant now = Instant.parse("2026-08-14T10:00:00Z");
        PhoneCredential phoneCredential = phoneCredential(7L, now);
        SocialAccount oldBinding = socialAccount(11L, 7L, "old-hash", now.minusSeconds(600));
        when(phoneRepository.findByUserId(7L)).thenReturn(Optional.of(phoneCredential));
        when(socialRepository.findByProviderIdentityHash(
                SocialLoginProvider.ALIPAY,
                "new-hash",
                true
        )).thenReturn(Optional.empty());
        when(socialRepository.findByUserIdAndProvider(7L, SocialLoginProvider.ALIPAY))
                .thenReturn(Optional.of(oldBinding));
        when(socialRepository.save(any(SocialAccount.class))).thenAnswer(invocation -> invocation.getArgument(0));
        AccountSocialBindingTransactionService service = new AccountSocialBindingTransactionService(
                socialRepository,
                phoneRepository
        );

        AccountSocialBindingResult result = service.complete(
                challenge(7L),
                now
        );

        assertThat(result.operation()).isEqualTo(AccountSocialBindingOperation.REBIND);
        assertThat(result.changed()).isTrue();
        verify(socialRepository).deactivate(oldBinding.id());
        ArgumentCaptor<SocialAccount> savedBinding = ArgumentCaptor.forClass(SocialAccount.class);
        verify(socialRepository).save(savedBinding.capture());
        assertThat(savedBinding.getValue().userId()).isEqualTo(7L);
        assertThat(savedBinding.getValue().providerUserIdHash()).isEqualTo("new-hash");
    }

    /** Ensures one provider identity cannot be moved away from another canonical user. */
    @Test
    void completeShouldRejectProviderIdentityOwnedByAnotherUser() {
        SocialAccountRepository socialRepository = mock(SocialAccountRepository.class);
        PhoneCredentialRepository phoneRepository = mock(PhoneCredentialRepository.class);
        Instant now = Instant.parse("2026-08-14T10:10:00Z");
        when(phoneRepository.findByUserId(7L))
                .thenReturn(Optional.of(phoneCredential(7L, now)));
        when(socialRepository.findByProviderIdentityHash(
                SocialLoginProvider.ALIPAY,
                "new-hash",
                true
        )).thenReturn(Optional.of(socialAccount(12L, 9L, "new-hash", now.minusSeconds(30))));
        AccountSocialBindingTransactionService service = new AccountSocialBindingTransactionService(
                socialRepository,
                phoneRepository
        );

        assertThatThrownBy(() -> service.complete(
                challenge(7L),
                now
        )).isInstanceOf(SocialLoginException.class)
                .hasMessageContaining("another Memento Med account");
    }

    private AccountSocialBindingChallenge challenge(Long userId) {
        return new AccountSocialBindingChallenge(
                userId,
                SocialLoginProvider.ALIPAY,
                new ProtectedSocialIdentity("new-hash", "new-encrypted"),
                true,
                "Clinical Learner",
                null,
                AccountSocialBindingOperation.REBIND,
                "phone-hash"
        );
    }

    private PhoneCredential phoneCredential(Long userId, Instant now) {
        return new PhoneCredential(
                5L,
                userId,
                "phone-hash",
                "phone-encrypted",
                true,
                now.minusSeconds(3600),
                now.minusSeconds(60)
        );
    }

    private SocialAccount socialAccount(Long id, Long userId, String hash, Instant boundAt) {
        return new SocialAccount(
                id,
                userId,
                SocialLoginProvider.ALIPAY,
                hash,
                hash + "-encrypted",
                null,
                null,
                "Clinical Learner",
                null,
                true,
                boundAt,
                boundAt
        );
    }
}
