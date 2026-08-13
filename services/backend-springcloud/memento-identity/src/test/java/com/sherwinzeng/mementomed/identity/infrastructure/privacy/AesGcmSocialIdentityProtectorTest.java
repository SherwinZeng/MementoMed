package com.sherwinzeng.mementomed.identity.infrastructure.privacy;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import com.sherwinzeng.mementomed.identity.application.auth.SocialLoginException;
import com.sherwinzeng.mementomed.identity.domain.auth.ProtectedSocialIdentity;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginPrincipal;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginProvider;

/**
 * Unit tests for protecting third-party medical learner identifiers.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class AesGcmSocialIdentityProtectorTest {
    /**
     * Ensures provider identifiers are lookup-stable by hash but stored as randomized ciphertext.
     */
    @Test
    void protectShouldCreateStableHashAndRandomizedEncryptedPayload() {
        IdentityPrivacyProperties properties = new IdentityPrivacyProperties();
        properties.setProviderIdPepper("memento-med-identity-test-pepper");
        properties.setProviderIdEncryptionKey("memento-med-identity-test-encryption-secret");
        AesGcmSocialIdentityProtector protector = new AesGcmSocialIdentityProtector(properties);
        SocialLoginPrincipal principal = new SocialLoginPrincipal(
                SocialLoginProvider.ALIPAY,
                "2088721052419135",
                true,
                300L,
                300L
        );

        ProtectedSocialIdentity firstProtectedIdentity = protector.protect(principal);
        ProtectedSocialIdentity secondProtectedIdentity = protector.protect(principal);

        assertThat(firstProtectedIdentity.providerUserIdHash()).hasSize(64);
        assertThat(secondProtectedIdentity.providerUserIdHash())
                .isEqualTo(firstProtectedIdentity.providerUserIdHash());
        assertThat(firstProtectedIdentity.providerUserIdEncrypted())
                .doesNotContain("2088721052419135");
        assertThat(secondProtectedIdentity.providerUserIdEncrypted())
                .doesNotContain("2088721052419135")
                .isNotEqualTo(firstProtectedIdentity.providerUserIdEncrypted());
    }

    /**
     * Ensures missing privacy secrets fail closed before any plaintext persistence can happen.
     */
    @Test
    void protectShouldFailWhenPrivacyConfigurationIsMissing() {
        IdentityPrivacyProperties properties = new IdentityPrivacyProperties();
        AesGcmSocialIdentityProtector protector = new AesGcmSocialIdentityProtector(properties);
        SocialLoginPrincipal principal = new SocialLoginPrincipal(
                SocialLoginProvider.ALIPAY,
                "2088721052419135",
                true,
                300L,
                300L
        );

        assertThatThrownBy(() -> protector.protect(principal))
                .isInstanceOf(SocialLoginException.class)
                .hasMessageContaining("IDENTITY_PROVIDER_ID_PEPPER");
    }
}
