package com.sherwinzeng.mementomed.gateway.infrastructure.security;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Objects;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * Verifies self-signed Memento Med access tokens at the gateway boundary.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Component
public class DefaultGatewayTokenVerifier implements GatewayTokenVerifier {
    private static final int MIN_HS256_SECRET_BYTES = 32;

    private final GatewayAuthProperties properties;
    private final NimbusJwtDecoder jwtDecoder;
    private final JwtTimestampValidator timestampValidator = new JwtTimestampValidator();

    /**
     * Creates a verifier using the same HMAC secret as the identity service.
     *
     * @param properties gateway authentication properties
     */
    @Autowired
    public DefaultGatewayTokenVerifier(GatewayAuthProperties properties) {
        this.properties = Objects.requireNonNull(properties, "properties must not be null");
        this.jwtDecoder = NimbusJwtDecoder
                .withSecretKey(secretKey(properties.getTokenSecret()))
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }

    /**
     * Verifies one raw bearer token and returns propagation-safe user claims.
     *
     * @param token raw access token without the Bearer prefix
     * @return authenticated user claims
     */
    @Override
    public GatewayAuthenticatedUser verify(String token) {
        if (!StringUtils.hasText(token)) {
            throw new GatewayAuthenticationException("TOKEN_MISSING", "Authorization token is required.");
        }
        try {
            Jwt jwt = jwtDecoder.decode(token.trim());
            validateIssuer(jwt);
            validateTimestamp(jwt);
            return new GatewayAuthenticatedUser(
                    requiredClaim(jwt, "identity_user_id"),
                    requiredClaim(jwt, "public_user_id"),
                    requiredClaim(jwt, "session_id"),
                    requiredClaim(jwt, "device_id"),
                    requiredClaim(jwt, "client_type"),
                    requiredClaim(jwt, "login_provider")
            );
        } catch (GatewayAuthenticationException ex) {
            throw ex;
        } catch (JwtException ex) {
            throw new GatewayAuthenticationException("TOKEN_INVALID", "Authorization token is invalid.");
        }
    }

    private void validateIssuer(Jwt jwt) {
        String expectedIssuer = properties.getIssuer();
        String actualIssuer = jwt.getClaimAsString("iss");
        if (StringUtils.hasText(expectedIssuer)
                && !expectedIssuer.equals(actualIssuer)) {
            throw new GatewayAuthenticationException("TOKEN_ISSUER_INVALID", "Authorization token issuer is invalid.");
        }
    }

    private void validateTimestamp(Jwt jwt) {
        OAuth2TokenValidatorResult result = timestampValidator.validate(jwt);
        if (result.hasErrors()) {
            throw new GatewayAuthenticationException("TOKEN_EXPIRED", "Authorization token has expired.");
        }
        Instant expiresAt = jwt.getExpiresAt();
        if (expiresAt == null || expiresAt.isBefore(Instant.now())) {
            throw new GatewayAuthenticationException("TOKEN_EXPIRED", "Authorization token has expired.");
        }
    }

    private String requiredClaim(Jwt jwt, String claimName) {
        String value = jwt.getClaimAsString(claimName);
        if (!StringUtils.hasText(value)) {
            throw new GatewayAuthenticationException("TOKEN_CLAIM_MISSING", "Authorization token is incomplete.");
        }
        return value.trim();
    }

    private SecretKey secretKey(String secret) {
        byte[] secretBytes = StringUtils.hasText(secret)
                ? secret.getBytes(StandardCharsets.UTF_8)
                : new byte[0];
        if (secretBytes.length < MIN_HS256_SECRET_BYTES) {
            throw new IllegalStateException("IDENTITY_TOKEN_SECRET must be at least 32 bytes for gateway HS256 verification.");
        }
        return new SecretKeySpec(secretBytes, "HmacSHA256");
    }
}
