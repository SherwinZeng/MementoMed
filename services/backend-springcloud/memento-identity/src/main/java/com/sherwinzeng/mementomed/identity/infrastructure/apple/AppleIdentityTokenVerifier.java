package com.sherwinzeng.mementomed.identity.infrastructure.apple;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.sherwinzeng.mementomed.identity.application.auth.SocialLoginException;

/**
 * Verifies Apple identity JWT signatures, standard claims, audience, and login nonce.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Component
public class AppleIdentityTokenVerifier {
    private static final String SHA_256 = "SHA-256";

    private final AppleLoginProperties properties;
    private final NimbusJwtDecoder jwtDecoder;

    @Autowired
    public AppleIdentityTokenVerifier(AppleLoginProperties properties) {
        this.properties = Objects.requireNonNull(properties, "properties must not be null");
        String jwkSetUri = requireConfiguredUrl(properties.getJwkSetUri(), "APPLE_JWK_SET_URI");
        this.jwtDecoder = NimbusJwtDecoder.withJwkSetUri(jwkSetUri).build();
        OAuth2TokenValidator<Jwt> issuerValidator = JwtValidators.createDefaultWithIssuer(
                requireConfiguredUrl(properties.getIssuer(), "APPLE_ISSUER")
        );
        OAuth2TokenValidator<Jwt> audienceValidator = token -> validateAudience(token.getAudience());
        this.jwtDecoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(issuerValidator, audienceValidator));
    }

    /** Verifies one Apple identity token against the raw client nonce. */
    public VerifiedAppleIdentityToken verify(String identityToken, String rawNonce) {
        if (!StringUtils.hasText(identityToken) || !StringUtils.hasText(rawNonce)) {
            throw invalidAuthorization("Apple identity token and nonce are required.", null);
        }
        try {
            Jwt jwt = jwtDecoder.decode(identityToken.trim());
            verifyNonce(jwt.getClaimAsString("nonce"), rawNonce.trim());
            if (!StringUtils.hasText(jwt.getSubject())) {
                throw new SocialLoginException(
                        "APPLE_IDENTITY_MISSING",
                        "identity.auth.apple.identity-missing",
                        "Apple identity token did not contain a subject."
                );
            }
            return new VerifiedAppleIdentityToken(jwt.getSubject().trim());
        } catch (SocialLoginException exception) {
            throw exception;
        } catch (JwtException exception) {
            throw invalidAuthorization("Apple identity token validation failed.", exception);
        }
    }

    private OAuth2TokenValidatorResult validateAudience(List<String> audiences) {
        if (audiences != null && audiences.contains(properties.getClientId())) {
            return OAuth2TokenValidatorResult.success();
        }
        return OAuth2TokenValidatorResult.failure(new OAuth2Error(
                "invalid_token",
                "Apple identity token audience does not match this application.",
                null
        ));
    }

    private void verifyNonce(String tokenNonce, String rawNonce) {
        String expectedNonce = sha256(rawNonce);
        if (!StringUtils.hasText(tokenNonce) || !constantTimeEquals(expectedNonce, tokenNonce.trim())) {
            throw new SocialLoginException(
                    "APPLE_NONCE_INVALID",
                    "identity.auth.apple.nonce-invalid",
                    "Apple identity token nonce does not match the login request."
            );
        }
    }

    private String sha256(String value) {
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance(SHA_256).digest(value.getBytes(StandardCharsets.UTF_8))
            );
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available.", exception);
        }
    }

    private boolean constantTimeEquals(String expected, String actual) {
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                actual.getBytes(StandardCharsets.UTF_8)
        );
    }

    private String requireConfiguredUrl(String value, String configName) {
        if (!StringUtils.hasText(value)) {
            throw new SocialLoginException(
                    "APPLE_CONFIGURATION_MISSING",
                    "identity.auth.apple.configuration-missing",
                    configName + " is required."
            );
        }
        return value.trim();
    }

    private SocialLoginException invalidAuthorization(String message, Throwable cause) {
        return new SocialLoginException(
                "APPLE_AUTHORIZATION_INVALID",
                "identity.auth.apple.authorization-invalid",
                message,
                cause
        );
    }
}
