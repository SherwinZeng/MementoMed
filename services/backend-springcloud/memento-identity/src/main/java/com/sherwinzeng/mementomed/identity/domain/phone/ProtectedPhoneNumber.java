package com.sherwinzeng.mementomed.identity.domain.phone;

import java.util.Objects;

/**
 * Privacy-protected phone number data safe for identity persistence.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param phoneNumberHash deterministic phone number hash used for lookup
 * @param phoneNumberEncrypted encrypted phone number value for controlled recovery needs
 */
public record ProtectedPhoneNumber(
        String phoneNumberHash,
        String phoneNumberEncrypted
) {
    /**
     * Creates a protected phone number pair.
     *
     * @param phoneNumberHash deterministic phone number hash used for lookup
     * @param phoneNumberEncrypted encrypted phone number value for controlled recovery needs
     */
    public ProtectedPhoneNumber {
        Objects.requireNonNull(phoneNumberHash, "phoneNumberHash must not be null");
        phoneNumberHash = phoneNumberHash.trim();
        if (phoneNumberHash.isBlank()) {
            throw new IllegalArgumentException("phoneNumberHash must not be blank");
        }
        Objects.requireNonNull(phoneNumberEncrypted, "phoneNumberEncrypted must not be null");
        phoneNumberEncrypted = phoneNumberEncrypted.trim();
        if (phoneNumberEncrypted.isBlank()) {
            throw new IllegalArgumentException("phoneNumberEncrypted must not be blank");
        }
    }
}
