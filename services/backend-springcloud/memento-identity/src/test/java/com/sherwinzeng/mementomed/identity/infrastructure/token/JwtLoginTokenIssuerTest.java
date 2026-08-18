package com.sherwinzeng.mementomed.identity.infrastructure.token;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;

import javax.crypto.SecretKey;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;

import com.sherwinzeng.mementomed.identity.domain.auth.IdentityClientType;
import com.sherwinzeng.mementomed.identity.domain.auth.IssuedLoginTokens;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginPrincipal;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginProvider;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityAccountStatus;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUser;

/**
 * Unit tests for self-signed Memento Med login token issuing.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class JwtLoginTokenIssuerTest {
    /**
     * Ensures issued access tokens can be verified and refresh tokens are persisted by hash only.
     */
    @Test
    void issueShouldCreateDecodableJwtAndHashedRefreshToken() {
        IdentityTokenProperties properties = new IdentityTokenProperties();
        properties.setSecret("mingmingzeng-memento-med-identity-test-secret-2026");
        IdentityTokenConfiguration configuration = new IdentityTokenConfiguration();
        SecretKey secretKey = configuration.identityTokenSecretKey(properties);
        JwtEncoder jwtEncoder = configuration.identityJwtEncoder(secretKey);
        JwtDecoder jwtDecoder = configuration.identityJwtDecoder(secretKey);
        JwtLoginTokenIssuer issuer = new JwtLoginTokenIssuer(jwtEncoder, properties);
        Instant issuedAt = Instant.now();
        IdentityUser user = new IdentityUser(
                10001L,
                "usr_test_public",
                "Memento Med Learner",
                null,
                IdentityAccountStatus.ENABLED,
                "ALIPAY",
                issuedAt
        );
        SocialLoginPrincipal principal = new SocialLoginPrincipal(
                SocialLoginProvider.ALIPAY,
                "2088721052419135",
                true,
                300L,
                300L
        );

        IssuedLoginTokens tokens = issuer.issue(
                user,
                principal,
                IdentityClientType.APP,
                "dev_test_mobile",
                issuedAt
        );
        Jwt decodedAccessToken = jwtDecoder.decode(tokens.accessToken());

        assertThat(decodedAccessToken.getSubject()).isEqualTo("usr_test_public");
        assertThat(decodedAccessToken.getId()).isEqualTo(tokens.refreshTokenId());
        assertThat(decodedAccessToken.getClaimAsString("identity_user_id")).isEqualTo("10001");
        assertThat(decodedAccessToken.getClaimAsString("public_user_id")).isEqualTo("usr_test_public");
        assertThat(decodedAccessToken.getClaimAsString("session_id")).isEqualTo(tokens.refreshTokenId());
        assertThat(decodedAccessToken.getClaimAsString("device_id")).isEqualTo("dev_test_mobile");
        assertThat(decodedAccessToken.getClaimAsString("login_provider")).isEqualTo("ALIPAY");
        assertThat(decodedAccessToken.hasClaim("provider_user_id")).isFalse();
        assertThat(tokens.refreshToken()).isNotBlank();
        assertThat(tokens.refreshTokenHash()).hasSize(64);
        assertThat(tokens.refreshTokenHash()).isNotEqualTo(tokens.refreshToken());

        IssuedLoginTokens administrationTokens = issuer.issue(
                user,
                principal,
                IdentityClientType.ADMIN,
                "admin-workstation-1",
                issuedAt
        );
        Jwt decodedAdministrationToken = jwtDecoder.decode(administrationTokens.accessToken());
        assertThat(administrationTokens.accessTokenExpiresIn()).isEqualTo(900L);
        assertThat(decodedAdministrationToken.getClaimAsString("client_type")).isEqualTo("ADMIN");
    }
}
