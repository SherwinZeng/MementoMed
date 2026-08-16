package com.sherwinzeng.mementomed.identity.infrastructure.apple;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Objects;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.sherwinzeng.mementomed.identity.application.auth.SocialLoginException;
import com.sherwinzeng.mementomed.identity.application.auth.apple.AppleAuthorizationGrant;
import com.sherwinzeng.mementomed.identity.application.auth.apple.AppleOAuthGateway;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginPrincipal;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginProvider;

/**
 * Official Sign in with Apple adapter for native identity verification and code exchange.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Slf4j
@Component
public class AppleOAuthGatewayAdapter implements AppleOAuthGateway {
    private static final int MAXIMUM_DISPLAY_NAME_LENGTH = 128;

    private final AppleLoginProperties properties;
    private final AppleIdentityTokenVerifier identityTokenVerifier;
    private final AppleTokenExchangeClient tokenExchangeClient;

    @Autowired
    public AppleOAuthGatewayAdapter(
            AppleLoginProperties properties,
            AppleIdentityTokenVerifier identityTokenVerifier,
            AppleTokenExchangeClient tokenExchangeClient
    ) {
        this.properties = Objects.requireNonNull(properties, "properties must not be null");
        this.identityTokenVerifier = Objects.requireNonNull(
                identityTokenVerifier,
                "identityTokenVerifier must not be null"
        );
        this.tokenExchangeClient = Objects.requireNonNull(tokenExchangeClient, "tokenExchangeClient must not be null");
    }

    /** Validates both client and token-endpoint identity JWTs before accepting the Apple subject. */
    @Override
    public SocialLoginPrincipal authenticate(AppleAuthorizationGrant grant) {
        Objects.requireNonNull(grant, "grant must not be null");
        if (!properties.isEnabled()) {
            throw new SocialLoginException(
                    "APPLE_LOGIN_DISABLED",
                    "identity.auth.apple.disabled",
                    "Sign in with Apple is disabled."
            );
        }
        VerifiedAppleIdentityToken clientIdentity = identityTokenVerifier.verify(
                grant.identityToken(),
                grant.rawNonce()
        );
        AppleTokenResponse tokenResponse = tokenExchangeClient.exchange(grant.authorizationCode());
        VerifiedAppleIdentityToken exchangedIdentity = identityTokenVerifier.verify(
                tokenResponse.idToken(),
                grant.rawNonce()
        );
        if (!constantTimeEquals(clientIdentity.subject(), exchangedIdentity.subject())) {
            throw new SocialLoginException(
                    "APPLE_AUTHORIZATION_INVALID",
                    "identity.auth.apple.authorization-invalid",
                    "Apple authorization code and identity token belong to different users."
            );
        }
        log.info("Sign in with Apple verified for provider={}", SocialLoginProvider.APPLE);
        return new SocialLoginPrincipal(
                SocialLoginProvider.APPLE,
                exchangedIdentity.subject(),
                false,
                tokenResponse.expiresIn(),
                0L,
                displayName(grant.givenName(), grant.familyName()),
                null
        );
    }

    private String displayName(String givenName, String familyName) {
        String normalizedGivenName = normalizeNamePart(givenName);
        String normalizedFamilyName = normalizeNamePart(familyName);
        String combined = String.join(" ", normalizedGivenName, normalizedFamilyName).trim();
        if (combined.isBlank()) {
            return null;
        }
        return combined.length() <= MAXIMUM_DISPLAY_NAME_LENGTH
                ? combined
                : combined.substring(0, MAXIMUM_DISPLAY_NAME_LENGTH);
    }

    private String normalizeNamePart(String value) {
        if (!StringUtils.hasText(value)) {
            return "";
        }
        return value.replaceAll("[\\p{Cntrl}]", "").trim();
    }

    private boolean constantTimeEquals(String first, String second) {
        return MessageDigest.isEqual(
                first.getBytes(StandardCharsets.UTF_8),
                second.getBytes(StandardCharsets.UTF_8)
        );
    }
}
