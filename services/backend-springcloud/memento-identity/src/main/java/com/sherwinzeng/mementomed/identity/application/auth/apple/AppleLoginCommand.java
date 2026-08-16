package com.sherwinzeng.mementomed.identity.application.auth.apple;

import java.util.Objects;

import com.sherwinzeng.mementomed.identity.domain.auth.IdentityClientType;

/**
 * Command for native Sign in with Apple authentication.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param authorizationCode single-use authorization code
 * @param identityToken signed Apple identity JWT
 * @param rawNonce original login nonce
 * @param givenName optional first-authorization given name
 * @param familyName optional first-authorization family name
 * @param clientType client surface
 * @param installationId app-scoped installation identifier
 * @param deviceName human-readable device name
 */
public record AppleLoginCommand(
        String authorizationCode,
        String identityToken,
        String rawNonce,
        String givenName,
        String familyName,
        IdentityClientType clientType,
        String installationId,
        String deviceName
) {
    /** Normalizes Apple login input without interpreting provider claims. */
    public AppleLoginCommand {
        Objects.requireNonNull(clientType, "clientType must not be null");
        authorizationCode = normalize(authorizationCode);
        identityToken = normalize(identityToken);
        rawNonce = normalize(rawNonce);
        givenName = normalize(givenName);
        familyName = normalize(familyName);
        installationId = normalize(installationId);
        deviceName = normalize(deviceName);
    }

    /** Converts transport input into the provider verification grant. */
    public AppleAuthorizationGrant authorizationGrant() {
        return new AppleAuthorizationGrant(
                authorizationCode,
                identityToken,
                rawNonce,
                givenName,
                familyName
        );
    }

    private static String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
