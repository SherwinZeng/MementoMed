package com.sherwinzeng.mementomed.identity.application.auth.phone;

import com.sherwinzeng.mementomed.identity.domain.phone.PhoneNumber;
import com.sherwinzeng.mementomed.identity.domain.phone.ProtectedPhoneNumber;

/**
 * Protects phone numbers before lookup or persistence.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface PhoneNumberProtector {
    /**
     * Hashes and encrypts a normalized phone number.
     *
     * @param phoneNumber normalized phone number
     * @return protected phone number data
     */
    ProtectedPhoneNumber protect(PhoneNumber phoneNumber);
}
