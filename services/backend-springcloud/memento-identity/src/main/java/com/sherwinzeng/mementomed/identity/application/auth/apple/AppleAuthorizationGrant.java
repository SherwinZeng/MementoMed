package com.sherwinzeng.mementomed.identity.application.auth.apple;

/**
 * Native Apple authorization proof forwarded by a Memento Med client.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param authorizationCode single-use Apple authorization code
 * @param identityToken signed Apple identity token
 * @param rawNonce original nonce whose SHA-256 digest was sent to Apple
 * @param givenName optional name returned only during first authorization
 * @param familyName optional family name returned only during first authorization
 */
public record AppleAuthorizationGrant(
        String authorizationCode,
        String identityToken,
        String rawNonce,
        String givenName,
        String familyName
) {
}
