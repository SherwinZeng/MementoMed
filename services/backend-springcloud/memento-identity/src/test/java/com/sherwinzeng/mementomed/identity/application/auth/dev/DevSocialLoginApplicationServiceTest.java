package com.sherwinzeng.mementomed.identity.application.auth.dev;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.sherwinzeng.mementomed.identity.application.auth.SocialIdentityProtector;
import com.sherwinzeng.mementomed.identity.application.auth.session.AuthenticatedSessionApplicationService;
import com.sherwinzeng.mementomed.identity.application.auth.binding.IssuedSocialBindingTicket;
import com.sherwinzeng.mementomed.identity.application.auth.binding.SocialBindingChallenge;
import com.sherwinzeng.mementomed.identity.application.auth.binding.SocialBindingTicketProperties;
import com.sherwinzeng.mementomed.identity.application.auth.binding.SocialBindingTicketStore;
import com.sherwinzeng.mementomed.identity.domain.auth.IdentityClientType;
import com.sherwinzeng.mementomed.identity.domain.auth.IssuedLoginTokens;
import com.sherwinzeng.mementomed.identity.domain.auth.ProtectedSocialIdentity;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialAccount;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialAccountRepository;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginProvider;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginStatus;
import com.sherwinzeng.mementomed.identity.domain.phone.PhoneCredentialRepository;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityAccountStatus;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUser;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUserRepository;

/**
 * Unit tests for development social login orchestration.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class DevSocialLoginApplicationServiceTest {
    /**
     * Ensures a simulated provider cannot bypass first-login phone verification.
     */
    @Test
    void loginShouldIssueBindingTicketBeforeCreatingUser() {
        DevLoginProperties properties = new DevLoginProperties();
        properties.setEnabled(true);
        IdentityUserRepository userRepository = mock(IdentityUserRepository.class);
        SocialAccountRepository socialAccountRepository = mock(SocialAccountRepository.class);
        PhoneCredentialRepository phoneCredentialRepository = mock(PhoneCredentialRepository.class);
        AuthenticatedSessionApplicationService authenticatedSessionService = mock(
                AuthenticatedSessionApplicationService.class
        );
        SocialIdentityProtector identityProtector = principal -> new ProtectedSocialIdentity(
                "development-provider-hash",
                "development-provider-ciphertext"
        );
        SocialBindingTicketStore ticketStore = mock(SocialBindingTicketStore.class);
        SocialBindingTicketProperties ticketProperties = new SocialBindingTicketProperties();
        when(socialAccountRepository.findByProviderIdentityHash(
                SocialLoginProvider.QQ,
                "development-provider-hash",
                true
        )).thenReturn(Optional.empty());
        when(ticketStore.issue(any(SocialBindingChallenge.class), any()))
                .thenReturn(new IssuedSocialBindingTicket("binding-ticket", 300L));
        DevSocialLoginApplicationService service = new DevSocialLoginApplicationService(
                properties,
                new DevelopmentSocialPrincipalFactory(),
                userRepository,
                socialAccountRepository,
                phoneCredentialRepository,
                authenticatedSessionService,
                identityProtector,
                ticketStore,
                ticketProperties
        );

        DevSocialLoginResult result = service.login(new DevSocialLoginCommand(
                SocialLoginProvider.QQ,
                IdentityClientType.APP,
                "ios-simulator",
                "iPhone 17 Pro Max"
        ));

        assertThat(result.status()).isEqualTo(SocialLoginStatus.PHONE_BINDING_REQUIRED);
        assertThat(result.applicationTokenIssued()).isFalse();
        assertThat(result.bindingTicket().token()).isEqualTo("binding-ticket");
        assertThat(result.principal().provider()).isEqualTo(SocialLoginProvider.QQ);
        verify(userRepository, never()).save(any());
        verify(authenticatedSessionService, never()).issue(any(), any(), any(), any(), any(), any());
    }

    /**
     * Ensures a single legacy sandbox binding remains usable after deterministic identity rollout.
     */
    @Test
    void loginShouldResolveSingleLegacyDevelopmentBindingWithoutPhoneVerification() {
        DevLoginProperties properties = new DevLoginProperties();
        properties.setEnabled(true);
        IdentityUserRepository userRepository = mock(IdentityUserRepository.class);
        SocialAccountRepository socialAccountRepository = mock(SocialAccountRepository.class);
        PhoneCredentialRepository phoneCredentialRepository = mock(PhoneCredentialRepository.class);
        AuthenticatedSessionApplicationService authenticatedSessionService = mock(
                AuthenticatedSessionApplicationService.class
        );
        SocialIdentityProtector identityProtector = principal -> new ProtectedSocialIdentity(
                "stable-provider-hash",
                "stable-provider-ciphertext"
        );
        SocialBindingTicketStore ticketStore = mock(SocialBindingTicketStore.class);
        SocialBindingTicketProperties ticketProperties = new SocialBindingTicketProperties();
        Instant now = Instant.parse("2026-08-16T04:00:00Z");
        SocialAccount legacyBinding = new SocialAccount(
                10L,
                20L,
                SocialLoginProvider.ALIPAY,
                "legacy-provider-hash",
                "legacy-provider-ciphertext",
                null,
                null,
                "Legacy Alipay Learner",
                null,
                true,
                now,
                now
        );
        IdentityUser user = new IdentityUser(
                20L,
                "usr_bound_learner",
                "Bound Learner",
                null,
                IdentityAccountStatus.ENABLED,
                "APPLE",
                now
        );
        IssuedLoginTokens tokens = new IssuedLoginTokens(
                "Bearer",
                "access-token",
                "refresh-token",
                "refresh-token-id",
                "refresh-token-hash",
                "device-id",
                7_200L,
                2_592_000L,
                now,
                now.plusSeconds(7_200L),
                now.plusSeconds(2_592_000L)
        );
        when(socialAccountRepository.findByProviderIdentityHash(
                SocialLoginProvider.ALIPAY,
                "stable-provider-hash",
                true
        )).thenReturn(Optional.empty());
        when(socialAccountRepository.findByProviderAndSandbox(SocialLoginProvider.ALIPAY, true))
                .thenReturn(List.of(legacyBinding));
        when(phoneCredentialRepository.existsByUserId(20L)).thenReturn(true);
        when(userRepository.findById(20L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(IdentityUser.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(authenticatedSessionService.issue(any(), any(), any(), any(), any(), any())).thenReturn(tokens);
        DevSocialLoginApplicationService service = new DevSocialLoginApplicationService(
                properties,
                new DevelopmentSocialPrincipalFactory(),
                userRepository,
                socialAccountRepository,
                phoneCredentialRepository,
                authenticatedSessionService,
                identityProtector,
                ticketStore,
                ticketProperties
        );

        DevSocialLoginResult result = service.login(new DevSocialLoginCommand(
                SocialLoginProvider.ALIPAY,
                IdentityClientType.APP,
                "ios-simulator",
                "iPhone 17 Pro Max"
        ));

        assertThat(result.applicationTokenIssued()).isTrue();
        assertThat(result.user().publicUserId()).isEqualTo("usr_bound_learner");
        assertThat(result.bindingTicket()).isNull();
        verify(ticketStore, never()).issue(any(), any());
    }
}
