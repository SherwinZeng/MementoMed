package com.sherwinzeng.mementomed.identity.application.auth.dev;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginPrincipal;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginProvider;

/**
 * Unit tests for deterministic development social identities.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class DevelopmentSocialPrincipalFactoryTest {
    /**
     * Ensures login and account-binding callers receive the same provider identity.
     */
    @Test
    void createShouldReturnStableIdentityForProvider() {
        DevelopmentSocialPrincipalFactory factory = new DevelopmentSocialPrincipalFactory();

        SocialLoginPrincipal firstPrincipal = factory.create(SocialLoginProvider.ALIPAY);
        SocialLoginPrincipal secondPrincipal = factory.create(SocialLoginProvider.ALIPAY);

        assertThat(firstPrincipal.providerUserId()).isEqualTo("memento-med-dev-social-alipay");
        assertThat(secondPrincipal).isEqualTo(firstPrincipal);
        assertThat(firstPrincipal.sandbox()).isTrue();
    }
}
