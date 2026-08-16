package com.sherwinzeng.mementomed.identity.application.auth.phone;

import java.util.Locale;

/**
 * Business purpose that selects the SMS template and isolates verification codes.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public enum PhoneVerificationPurpose {
    /** Standard phone verification login using template 100001. */
    LOGIN,

    /** First social login or account operation binding a phone using template 100004. */
    BIND_PHONE,

    /** Existing phone ownership verification using template 100005. */
    VERIFY_BOUND_PHONE;

    /**
     * Parses an optional API value while preserving regular login compatibility.
     *
     * @param value optional purpose code
     * @return parsed purpose, or LOGIN when absent
     */
    public static PhoneVerificationPurpose fromNullable(String value) {
        if (value == null || value.isBlank()) {
            return LOGIN;
        }
        return valueOf(value.trim().toUpperCase(Locale.ROOT));
    }
}
