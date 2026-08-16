package com.sherwinzeng.mementomed.identity.application.auth.binding;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.sherwinzeng.mementomed.identity.application.auth.session.AuthenticatedSessionApplicationService;
import com.sherwinzeng.mementomed.identity.domain.auth.IdentityClientType;
import com.sherwinzeng.mementomed.identity.domain.auth.IssuedLoginTokens;
import com.sherwinzeng.mementomed.identity.domain.auth.ProtectedSocialIdentity;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialAccount;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialAccountRepository;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginProvider;
import com.sherwinzeng.mementomed.identity.domain.phone.PhoneCredential;
import com.sherwinzeng.mementomed.identity.domain.phone.PhoneCredentialRepository;
import com.sherwinzeng.mementomed.identity.domain.phone.ProtectedPhoneNumber;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityAccountStatus;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUser;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUserRepository;

/**
 * Unit tests for canonical account creation from verified social and phone identities.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class SocialPhoneBindingTransactionServiceTest {
    /**
     * Ensures one first-time social login creates exactly one user owning both login identities.
     */
    @Test
    void completeShouldCreateOneCanonicalUserForPhoneAndAlipay() {
        IdentityUserRepository userRepository = mock(IdentityUserRepository.class);
        PhoneCredentialRepository phoneRepository = mock(PhoneCredentialRepository.class);
        SocialAccountRepository socialRepository = mock(SocialAccountRepository.class);
        AuthenticatedSessionApplicationService authenticatedSessionService = mock(
                AuthenticatedSessionApplicationService.class
        );
        Instant now = Instant.parse("2026-08-14T04:00:00Z");

        when(phoneRepository.findByPhoneNumberHash("phone-hash")).thenReturn(Optional.empty());
        when(socialRepository.findByProviderIdentityHash(
                SocialLoginProvider.ALIPAY,
                "alipay-hash",
                true
        )).thenReturn(Optional.empty());
        when(userRepository.save(any(IdentityUser.class))).thenAnswer(invocation -> {
            IdentityUser user = invocation.getArgument(0);
            if (user.id() != null) {
                return user;
            }
            return new IdentityUser(
                    42L,
                    user.publicUserId(),
                    user.displayName(),
                    user.avatarUrl(),
                    IdentityAccountStatus.ENABLED,
                    user.registrationProvider(),
                    user.lastLoginAt()
            );
        });
        when(phoneRepository.save(any(PhoneCredential.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(socialRepository.save(any(SocialAccount.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(authenticatedSessionService.issue(any(), any(), any(), any(), any(), any()))
                .thenReturn(tokens(now));

        SocialPhoneBindingTransactionService service = new SocialPhoneBindingTransactionService(
                userRepository,
                phoneRepository,
                socialRepository,
                authenticatedSessionService,
                () -> "usr_canonical_001"
        );
        SocialBindingChallenge challenge = new SocialBindingChallenge(
                SocialLoginProvider.ALIPAY,
                new ProtectedSocialIdentity("alipay-hash", "alipay-encrypted"),
                true,
                "Clinical Learner",
                "https://avatar.example.com/profile.png",
                IdentityClientType.APP,
                "device-001",
                "iPhone 17 Pro Max",
                null
        );

        SocialPhoneBindingTransactionResult result = service.complete(
                challenge,
                new ProtectedPhoneNumber("phone-hash", "phone-encrypted"),
                now
        );

        assertThat(result.newUser()).isTrue();
        assertThat(result.user().id()).isEqualTo(42L);
        assertThat(result.user().displayName()).isEqualTo("Clinical Learner");
        assertThat(result.tokens().accessToken()).isEqualTo("access-token");

        ArgumentCaptor<PhoneCredential> phoneCaptor = ArgumentCaptor.forClass(PhoneCredential.class);
        ArgumentCaptor<SocialAccount> socialCaptor = ArgumentCaptor.forClass(SocialAccount.class);
        verify(phoneRepository).save(phoneCaptor.capture());
        verify(socialRepository).save(socialCaptor.capture());
        assertThat(phoneCaptor.getValue().userId()).isEqualTo(42L);
        assertThat(socialCaptor.getValue().userId()).isEqualTo(42L);
        assertThat(socialCaptor.getValue().providerAvatarUrl())
                .isEqualTo("https://avatar.example.com/profile.png");
    }

    /**
     * Ensures a new provider identity is attached to the user already owning the verified phone.
     */
    @Test
    void completeShouldReuseExistingPhoneUserInsteadOfCreatingDuplicateAccount() {
        IdentityUserRepository userRepository = mock(IdentityUserRepository.class);
        PhoneCredentialRepository phoneRepository = mock(PhoneCredentialRepository.class);
        SocialAccountRepository socialRepository = mock(SocialAccountRepository.class);
        AuthenticatedSessionApplicationService authenticatedSessionService = mock(
                AuthenticatedSessionApplicationService.class
        );
        Instant now = Instant.parse("2026-08-14T04:10:00Z");
        IdentityUser existingUser = new IdentityUser(
                7L,
                "usr_existing_007",
                "Existing Learner",
                null,
                IdentityAccountStatus.ENABLED,
                "PHONE",
                now.minusSeconds(600)
        );
        PhoneCredential credential = new PhoneCredential(
                9L,
                existingUser.id(),
                "phone-hash",
                "phone-encrypted",
                true,
                now.minusSeconds(600),
                now.minusSeconds(600)
        );
        when(phoneRepository.findByPhoneNumberHash("phone-hash")).thenReturn(Optional.of(credential));
        when(userRepository.findById(existingUser.id())).thenReturn(Optional.of(existingUser));
        when(userRepository.save(any(IdentityUser.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(phoneRepository.save(any(PhoneCredential.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(socialRepository.findByProviderIdentityHash(
                SocialLoginProvider.ALIPAY,
                "alipay-hash",
                true
        )).thenReturn(Optional.empty());
        when(socialRepository.save(any(SocialAccount.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(authenticatedSessionService.issue(any(), any(), any(), any(), any(), any()))
                .thenReturn(tokens(now));
        SocialPhoneBindingTransactionService service = new SocialPhoneBindingTransactionService(
                userRepository,
                phoneRepository,
                socialRepository,
                authenticatedSessionService,
                () -> "must-not-be-used"
        );

        SocialPhoneBindingTransactionResult result = service.complete(
                challenge(),
                new ProtectedPhoneNumber("phone-hash", "phone-encrypted"),
                now
        );

        assertThat(result.newUser()).isFalse();
        assertThat(result.user().id()).isEqualTo(existingUser.id());
        ArgumentCaptor<SocialAccount> socialCaptor = ArgumentCaptor.forClass(SocialAccount.class);
        verify(socialRepository).save(socialCaptor.capture());
        assertThat(socialCaptor.getValue().userId()).isEqualTo(existingUser.id());
    }

    private SocialBindingChallenge challenge() {
        return new SocialBindingChallenge(
                SocialLoginProvider.ALIPAY,
                new ProtectedSocialIdentity("alipay-hash", "alipay-encrypted"),
                true,
                "Clinical Learner",
                "https://avatar.example.com/profile.png",
                IdentityClientType.APP,
                "device-001",
                "iPhone 17 Pro Max",
                null
        );
    }

    private IssuedLoginTokens tokens(Instant issuedAt) {
        return new IssuedLoginTokens(
                "Bearer",
                "access-token",
                "refresh-token",
                "refresh-token-id",
                "refresh-token-hash",
                "dev_test_mobile",
                7200L,
                2592000L,
                issuedAt,
                issuedAt.plusSeconds(7200L),
                issuedAt.plusSeconds(2592000L)
        );
    }
}
