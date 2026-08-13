package com.sherwinzeng.mementomed.identity.application.auth;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginPrincipal;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginProvider;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginStatus;

/**
 * Unit tests for Alipay sandbox login application orchestration.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class AlipaySandboxLoginApplicationServiceTest {
    /**
     * Ensures the first Alipay login iteration only verifies provider identity.
     */
    @Test
    void loginShouldVerifyAlipayIdentityWithoutIssuingApplicationToken() {
        AlipayOAuthGateway gateway = authorizationCode -> new SocialLoginPrincipal(
                SocialLoginProvider.ALIPAY,
                "2088721052419135",
                true,
                300L,
                300L
        );
        AlipaySandboxLoginApplicationService service = new AlipaySandboxLoginApplicationService(gateway);

        AlipaySandboxLoginResult result = service.login(new AlipaySandboxLoginCommand("auth-code"));

        assertThat(result.status()).isEqualTo(SocialLoginStatus.PROVIDER_IDENTITY_VERIFIED);
        assertThat(result.applicationTokenIssued()).isFalse();
        assertThat(result.principal().provider()).isEqualTo(SocialLoginProvider.ALIPAY);
        assertThat(result.principal().providerUserId()).isEqualTo("2088721052419135");
    }
}
