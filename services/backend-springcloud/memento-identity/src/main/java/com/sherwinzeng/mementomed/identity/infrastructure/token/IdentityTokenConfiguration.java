package com.sherwinzeng.mementomed.identity.infrastructure.token;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.OctetSequenceKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

/**
 * Token infrastructure configuration for self-signed Memento Med JWTs.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Configuration
@EnableConfigurationProperties(IdentityTokenProperties.class)
public class IdentityTokenConfiguration {
    private static final int MIN_HS256_SECRET_BYTES = 32;

    /**
     * Creates the HMAC secret key used to sign and verify local access tokens.
     *
     * @param properties token properties
     * @return HMAC secret key
     */
    @Bean
    public SecretKey identityTokenSecretKey(IdentityTokenProperties properties) {
        byte[] secretBytes = properties.getSecret().getBytes(java.nio.charset.StandardCharsets.UTF_8);
        if (secretBytes.length < MIN_HS256_SECRET_BYTES) {
            throw new IllegalStateException("IDENTITY_TOKEN_SECRET must be at least 32 bytes for HS256.");
        }
        return new SecretKeySpec(secretBytes, "HmacSHA256");
    }

    /**
     * Creates a JWT encoder for Memento Med access tokens.
     *
     * @param identityTokenSecretKey HMAC secret key
     * @return JWT encoder
     */
    @Bean
    public JwtEncoder identityJwtEncoder(SecretKey identityTokenSecretKey) {
        OctetSequenceKey jwk = new OctetSequenceKey.Builder(identityTokenSecretKey).build();
        JWKSource<SecurityContext> jwkSource = new ImmutableJWKSet<>(new JWKSet(jwk));
        return new NimbusJwtEncoder(jwkSource);
    }

    /**
     * Creates a JWT decoder for validating Memento Med access tokens.
     *
     * @param identityTokenSecretKey HMAC secret key
     * @return JWT decoder
     */
    @Bean
    public JwtDecoder identityJwtDecoder(SecretKey identityTokenSecretKey) {
        return NimbusJwtDecoder
                .withSecretKey(identityTokenSecretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }
}
