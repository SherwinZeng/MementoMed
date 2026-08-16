package com.sherwinzeng.mementomed.identity.domain.phone;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Normalized mainland China phone number used for SMS verification login.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param value E.164-like normalized phone number
 */
public record PhoneNumber(String value) {
    private static final Pattern MAINLAND_CHINA_MOBILE = Pattern.compile("^1[3-9]\\d{9}$");
    private static final String CHINA_COUNTRY_CODE = "+86";

    /**
     * Creates a validated normalized phone number.
     *
     * @param value E.164-like normalized phone number
     */
    public PhoneNumber {
        Objects.requireNonNull(value, "value must not be null");
        value = value.trim();
        if (!value.startsWith(CHINA_COUNTRY_CODE)) {
            throw new IllegalArgumentException("Phone number must use the +86 country code.");
        }
        String nationalNumber = value.substring(CHINA_COUNTRY_CODE.length());
        if (!MAINLAND_CHINA_MOBILE.matcher(nationalNumber).matches()) {
            throw new IllegalArgumentException("Phone number is not a valid mainland China mobile number.");
        }
    }

    /**
     * Normalizes user-entered phone number text.
     *
     * @param rawPhoneNumber phone number entered by the learner
     * @return normalized phone number
     */
    public static PhoneNumber from(String rawPhoneNumber) {
        Objects.requireNonNull(rawPhoneNumber, "rawPhoneNumber must not be null");
        String compact = rawPhoneNumber
                .replace(" ", "")
                .replace("-", "")
                .replace("(", "")
                .replace(")", "")
                .trim();
        if (compact.startsWith(CHINA_COUNTRY_CODE)) {
            return new PhoneNumber(compact);
        }
        if (compact.startsWith("86") && compact.length() == 13) {
            return new PhoneNumber(CHINA_COUNTRY_CODE + compact.substring(2));
        }
        return new PhoneNumber(CHINA_COUNTRY_CODE + compact);
    }

    /**
     * Returns the mainland China national mobile number without country code.
     *
     * @return national mobile number accepted by domestic SMS providers
     */
    public String nationalNumber() {
        return value.substring(CHINA_COUNTRY_CODE.length());
    }

    /**
     * Returns a privacy-safe national number for account confirmation screens.
     *
     * @return masked national mobile number
     */
    public String maskedNationalNumber() {
        String nationalNumber = nationalNumber();
        return nationalNumber.substring(0, 3) + "****" + nationalNumber.substring(7);
    }
}
