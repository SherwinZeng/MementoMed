package com.sherwinzeng.mementomed.identity.domain.phone;

import java.time.Instant;
import java.util.Objects;

/**
 * Verified phone login credential bound to one local Memento Med identity user.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param id phone credential identifier
 * @param userId local Memento Med user identifier
 * @param phoneNumberHash deterministic phone number hash used for lookup
 * @param phoneNumberEncrypted encrypted phone number value
 * @param verified whether this phone credential has completed SMS verification
 * @param boundAt time when the phone credential was bound
 * @param lastLoginAt latest successful phone verification login time
 */
public record PhoneCredential(
        Long id,
        Long userId,
        String phoneNumberHash,
        String phoneNumberEncrypted,
        boolean verified,
        Instant boundAt,
        Instant lastLoginAt
) {
    /**
     * Creates a normalized phone credential.
     *
     * @param id phone credential identifier
     * @param userId local Memento Med user identifier
     * @param phoneNumberHash deterministic phone number hash used for lookup
     * @param phoneNumberEncrypted encrypted phone number value
     * @param verified whether this phone credential has completed SMS verification
     * @param boundAt time when the phone credential was bound
     * @param lastLoginAt latest successful phone verification login time
     */
    public PhoneCredential {
        Objects.requireNonNull(userId, "userId must not be null");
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
        Objects.requireNonNull(boundAt, "boundAt must not be null");
    }

    /**
     * Creates a verified phone credential for a newly registered local user.
     *
     * @param userId local Memento Med user identifier
     * @param protectedPhoneNumber protected phone number data
     * @param loginTime login time that completed SMS verification
     * @return phone credential ready to persist
     */
    public static PhoneCredential bind(
            Long userId,
            ProtectedPhoneNumber protectedPhoneNumber,
            Instant loginTime
    ) {
        Objects.requireNonNull(protectedPhoneNumber, "protectedPhoneNumber must not be null");
        Objects.requireNonNull(loginTime, "loginTime must not be null");
        return new PhoneCredential(
                null,
                userId,
                protectedPhoneNumber.phoneNumberHash(),
                protectedPhoneNumber.phoneNumberEncrypted(),
                true,
                loginTime,
                loginTime
        );
    }

    /**
     * Records a successful phone verification login.
     *
     * @param loginTime login time
     * @return updated phone credential
     */
    public PhoneCredential markLoggedIn(Instant loginTime) {
        Objects.requireNonNull(loginTime, "loginTime must not be null");
        return new PhoneCredential(
                id,
                userId,
                phoneNumberHash,
                phoneNumberEncrypted,
                verified,
                boundAt,
                loginTime
        );
    }
}
