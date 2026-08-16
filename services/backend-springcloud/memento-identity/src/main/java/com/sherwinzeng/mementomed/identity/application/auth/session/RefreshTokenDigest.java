package com.sherwinzeng.mementomed.identity.application.auth.session;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Produces irreversible refresh token digests for persistence lookups.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
final class RefreshTokenDigest {
    private RefreshTokenDigest() {
    }

    /**
     * Hashes one raw refresh token using SHA-256.
     *
     * @param refreshToken raw refresh token held by the client
     * @return lowercase hexadecimal SHA-256 digest
     */
    static String sha256(String refreshToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(refreshToken.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 digest is not available.", ex);
        }
    }
}
