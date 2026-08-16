package com.sherwinzeng.mementomed.identity.infrastructure.apple;

import java.security.interfaces.ECPrivateKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Objects;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.ECDSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.sherwinzeng.mementomed.identity.application.auth.SocialLoginException;

/**
 * Creates short-lived ES256 client-secret JWTs accepted by Apple's token endpoint.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Component
public class AppleClientSecretFactory {
    private static final Duration MAXIMUM_CLIENT_SECRET_TTL = Duration.ofDays(180);

    private final AppleLoginProperties properties;
    private final ApplePrivateKeyLoader privateKeyLoader;

    @Autowired
    public AppleClientSecretFactory(
            AppleLoginProperties properties,
            ApplePrivateKeyLoader privateKeyLoader
    ) {
        this.properties = Objects.requireNonNull(properties, "properties must not be null");
        this.privateKeyLoader = Objects.requireNonNull(privateKeyLoader, "privateKeyLoader must not be null");
    }

    /** Creates a new Apple client secret so no long-lived derived secret is persisted. */
    public String create(Instant issuedAt) {
        Objects.requireNonNull(issuedAt, "issuedAt must not be null");
        String teamId = requireText(properties.getTeamId(), "APPLE_TEAM_ID");
        String clientId = requireText(properties.getClientId(), "APPLE_CLIENT_ID");
        String keyId = requireText(properties.getKeyId(), "APPLE_KEY_ID");
        String issuer = requireText(properties.getIssuer(), "APPLE_ISSUER");
        Duration ttl = properties.getClientSecretTtl();
        if (ttl == null || ttl.isZero() || ttl.isNegative() || ttl.compareTo(MAXIMUM_CLIENT_SECRET_TTL) > 0) {
            throw configurationInvalid("APPLE_CLIENT_SECRET_TTL must be between zero and 180 days.", null);
        }

        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .issuer(teamId)
                .subject(clientId)
                .audience(issuer)
                .issueTime(Date.from(issuedAt))
                .expirationTime(Date.from(issuedAt.plus(ttl)))
                .build();
        SignedJWT clientSecret = new SignedJWT(
                new JWSHeader.Builder(JWSAlgorithm.ES256).keyID(keyId).build(),
                claims
        );
        try {
            ECPrivateKey privateKey = privateKeyLoader.load();
            clientSecret.sign(new ECDSASigner(privateKey));
            return clientSecret.serialize();
        } catch (JOSEException exception) {
            throw configurationInvalid("Apple client secret signing failed.", exception);
        }
    }

    private String requireText(String value, String configName) {
        if (!StringUtils.hasText(value)) {
            throw new SocialLoginException(
                    "APPLE_CONFIGURATION_MISSING",
                    "identity.auth.apple.configuration-missing",
                    configName + " is required."
            );
        }
        return value.trim();
    }

    private SocialLoginException configurationInvalid(String message, Throwable cause) {
        return new SocialLoginException(
                "APPLE_CONFIGURATION_INVALID",
                "identity.auth.apple.configuration-invalid",
                message,
                cause
        );
    }
}
