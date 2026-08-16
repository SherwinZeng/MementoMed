package com.sherwinzeng.mementomed.identity.application.auth.phone;

import com.sherwinzeng.mementomed.identity.domain.phone.PhoneNumber;

/**
 * Recovers a phone number from encrypted identity storage for controlled internal use.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface PhoneNumberRevealer {
    /**
     * Decrypts a persisted phone number without exposing it through an external API.
     *
     * @param encryptedPhoneNumber encrypted phone number from identity storage
     * @return validated normalized phone number
     */
    PhoneNumber reveal(String encryptedPhoneNumber);
}
