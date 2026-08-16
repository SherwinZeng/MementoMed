package com.sherwinzeng.mementomed.identity.infrastructure.apple;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import com.sherwinzeng.mementomed.identity.application.auth.SocialLoginException;
import com.sherwinzeng.mementomed.identity.application.auth.apple.AppleAuthorizationGrant;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginPrincipal;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginProvider;

/**
 * Unit tests for server-side Apple authorization verification.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class AppleOAuthGatewayAdapterTest {
    /** Ensures the adapter accepts only matching client and code-exchange identities. */
    @Test
    void authenticateShouldVerifyBothAppleIdentityTokens() {
        AppleLoginProperties properties = new AppleLoginProperties();
        properties.setEnabled(true);
        AppleIdentityTokenVerifier verifier = mock(AppleIdentityTokenVerifier.class);
        AppleTokenExchangeClient tokenExchangeClient = mock(AppleTokenExchangeClient.class);
        AppleAuthorizationGrant grant = grant();
        when(verifier.verify("client-identity-token", "raw-nonce"))
                .thenReturn(new VerifiedAppleIdentityToken("apple-user-001"));
        when(tokenExchangeClient.exchange("single-use-code"))
                .thenReturn(new AppleTokenResponse(
                        "provider-access-token",
                        3600L,
                        "exchange-identity-token",
                        "provider-refresh-token",
                        "Bearer"
                ));
        when(verifier.verify("exchange-identity-token", "raw-nonce"))
                .thenReturn(new VerifiedAppleIdentityToken("apple-user-001"));
        AppleOAuthGatewayAdapter adapter = new AppleOAuthGatewayAdapter(properties, verifier, tokenExchangeClient);

        SocialLoginPrincipal principal = adapter.authenticate(grant);

        assertThat(principal.provider()).isEqualTo(SocialLoginProvider.APPLE);
        assertThat(principal.providerUserId()).isEqualTo("apple-user-001");
        assertThat(principal.providerDisplayName()).isEqualTo("Sherwin Zeng");
        assertThat(principal.sandbox()).isFalse();
        verify(tokenExchangeClient).exchange("single-use-code");
        verify(verifier).verify("client-identity-token", "raw-nonce");
        verify(verifier).verify("exchange-identity-token", "raw-nonce");
    }

    /** Ensures a code cannot be combined with another learner's identity token. */
    @Test
    void authenticateShouldRejectMismatchedAppleSubjects() {
        AppleLoginProperties properties = new AppleLoginProperties();
        properties.setEnabled(true);
        AppleIdentityTokenVerifier verifier = mock(AppleIdentityTokenVerifier.class);
        AppleTokenExchangeClient tokenExchangeClient = mock(AppleTokenExchangeClient.class);
        when(verifier.verify("client-identity-token", "raw-nonce"))
                .thenReturn(new VerifiedAppleIdentityToken("apple-user-001"));
        when(tokenExchangeClient.exchange("single-use-code"))
                .thenReturn(new AppleTokenResponse(null, 3600L, "exchange-identity-token", null, "Bearer"));
        when(verifier.verify("exchange-identity-token", "raw-nonce"))
                .thenReturn(new VerifiedAppleIdentityToken("apple-user-002"));
        AppleOAuthGatewayAdapter adapter = new AppleOAuthGatewayAdapter(properties, verifier, tokenExchangeClient);

        assertThatThrownBy(() -> adapter.authenticate(grant()))
                .isInstanceOfSatisfying(SocialLoginException.class, exception ->
                        assertThat(exception.code()).isEqualTo("APPLE_AUTHORIZATION_INVALID")
                );
    }

    private AppleAuthorizationGrant grant() {
        return new AppleAuthorizationGrant(
                "single-use-code",
                "client-identity-token",
                "raw-nonce",
                "Sherwin",
                "Zeng"
        );
    }
}
