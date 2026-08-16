package com.sherwinzeng.mementomed.identity.application.account.binding;

import java.util.Objects;

import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginProvider;

/**
 * Command that exchanges provider authorization for an account binding ticket.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param provider social provider selected by the learner
 * @param authorizationCode provider authorization code or development authorization nonce
 * @param developmentSimulation whether local provider simulation is explicitly requested
 * @param identityToken optional provider identity token required by Apple
 * @param rawNonce optional original nonce required by Apple
 * @param givenName optional first-authorization Apple given name
 * @param familyName optional first-authorization Apple family name
 */
public record AccountSocialAuthorizationCommand(
        SocialLoginProvider provider,
        String authorizationCode,
        boolean developmentSimulation,
        String identityToken,
        String rawNonce,
        String givenName,
        String familyName
) {
    /** Validates one provider authorization command. */
    public AccountSocialAuthorizationCommand {
        Objects.requireNonNull(provider, "provider must not be null");
        Objects.requireNonNull(authorizationCode, "authorizationCode must not be null");
        authorizationCode = authorizationCode.trim();
        if (authorizationCode.isBlank()) {
            throw new IllegalArgumentException("authorizationCode must not be blank");
        }
        if (provider == SocialLoginProvider.PHONE || provider == SocialLoginProvider.DEV) {
            throw new IllegalArgumentException("provider must be an external social provider");
        }
        identityToken = normalize(identityToken);
        rawNonce = normalize(rawNonce);
        givenName = normalize(givenName);
        familyName = normalize(familyName);
    }

    /** Creates an authorization command for providers that only require an authorization code. */
    public AccountSocialAuthorizationCommand(
            SocialLoginProvider provider,
            String authorizationCode,
            boolean developmentSimulation
    ) {
        this(provider, authorizationCode, developmentSimulation, null, null, null, null);
    }

    private static String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
