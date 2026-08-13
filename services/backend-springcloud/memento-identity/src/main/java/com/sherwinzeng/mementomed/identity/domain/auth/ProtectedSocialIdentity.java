package com.sherwinzeng.mementomed.identity.domain.auth;

import java.util.Objects;

/**
 * Protected representation of a third-party medical learner identity identifier.
 *
 * <p>The hash supports deterministic lookup. The encrypted value keeps the original provider
 * identifier recoverable for future unlinking or audit workflows without plaintext persistence.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param providerUserIdHash deterministic provider identifier hash used for lookup
 * @param providerUserIdEncrypted encrypted provider identifier payload
 */
public record ProtectedSocialIdentity(
        String providerUserIdHash,
        String providerUserIdEncrypted
) {
    /**
     * Creates a normalized protected social identity.
     *
     * @param providerUserIdHash deterministic provider identifier hash used for lookup
     * @param providerUserIdEncrypted encrypted provider identifier payload
     */
    public ProtectedSocialIdentity {
        Objects.requireNonNull(providerUserIdHash, "providerUserIdHash must not be null");
        Objects.requireNonNull(providerUserIdEncrypted, "providerUserIdEncrypted must not be null");
        providerUserIdHash = providerUserIdHash.trim();
        providerUserIdEncrypted = providerUserIdEncrypted.trim();
        if (providerUserIdHash.isBlank()) {
            throw new IllegalArgumentException("providerUserIdHash must not be blank");
        }
        if (providerUserIdEncrypted.isBlank()) {
            throw new IllegalArgumentException("providerUserIdEncrypted must not be blank");
        }
    }
}
