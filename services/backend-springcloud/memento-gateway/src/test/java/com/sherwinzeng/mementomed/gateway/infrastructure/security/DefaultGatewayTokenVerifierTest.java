package com.sherwinzeng.mementomed.gateway.infrastructure.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.time.Instant;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.OctetSequenceKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

/**
 * Unit tests for gateway verification of identity-issued access tokens.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class DefaultGatewayTokenVerifierTest {
    private static final String SECRET = "mingmingzeng-memento-med-identity-test-secret-2026";

    /**
     * Ensures the gateway accepts the same HS256 access token format issued by identity.
     */
    @Test
    void verifyShouldAcceptIdentityIssuedToken() {
        DefaultGatewayTokenVerifier verifier = new DefaultGatewayTokenVerifier(properties());
        String token = issueToken();

        GatewayAuthenticatedUser authenticatedUser = verifier.verify(token);

        assertThat(authenticatedUser.userId()).isEqualTo("10001");
        assertThat(authenticatedUser.publicUserId()).isEqualTo("usr_test_public");
        assertThat(authenticatedUser.sessionId()).isEqualTo("session_001");
        assertThat(authenticatedUser.deviceId()).isEqualTo("dev_test_mobile");
        assertThat(authenticatedUser.clientType()).isEqualTo("APP");
        assertThat(authenticatedUser.loginProvider()).isEqualTo("PHONE");
    }

    /**
     * Ensures the gateway rejects incomplete access tokens before forwarding requests.
     */
    @Test
    void verifyShouldRejectTokenMissingGatewayClaims() {
        DefaultGatewayTokenVerifier verifier = new DefaultGatewayTokenVerifier(properties());
        JwtEncoder encoder = jwtEncoder();
        Instant now = Instant.now();
        String token = encoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(),
                JwtClaimsSet.builder()
                        .issuer("memento-identity")
                        .subject("usr_test_public")
                        .issuedAt(now)
                        .expiresAt(now.plusSeconds(300))
                        .build()
        )).getTokenValue();

        assertThatThrownBy(() -> verifier.verify(token))
                .isInstanceOf(GatewayAuthenticationException.class)
                .hasMessageContaining("incomplete");
    }

    private GatewayAuthProperties properties() {
        GatewayAuthProperties properties = new GatewayAuthProperties();
        properties.setIssuer("memento-identity");
        properties.setTokenSecret(SECRET);
        return properties;
    }

    private String issueToken() {
        JwtEncoder encoder = jwtEncoder();
        Instant now = Instant.now();
        return encoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(),
                JwtClaimsSet.builder()
                        .issuer("memento-identity")
                        .subject("usr_test_public")
                        .id("session_001")
                        .issuedAt(now)
                        .expiresAt(now.plusSeconds(300))
                        .claim("identity_user_id", "10001")
                        .claim("public_user_id", "usr_test_public")
                        .claim("session_id", "session_001")
                        .claim("device_id", "dev_test_mobile")
                        .claim("client_type", "APP")
                        .claim("login_provider", "PHONE")
                        .build()
        )).getTokenValue();
    }

    private JwtEncoder jwtEncoder() {
        SecretKey secretKey = new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        OctetSequenceKey jwk = new OctetSequenceKey.Builder(secretKey).build();
        JWKSource<SecurityContext> jwkSource = new ImmutableJWKSet<>(new JWKSet(jwk));
        return new NimbusJwtEncoder(jwkSource);
    }
}
