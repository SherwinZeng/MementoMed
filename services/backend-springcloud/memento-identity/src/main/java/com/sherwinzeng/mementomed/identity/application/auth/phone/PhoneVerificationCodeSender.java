package com.sherwinzeng.mementomed.identity.application.auth.phone;

import com.sherwinzeng.mementomed.identity.domain.phone.PhoneNumber;

/**
 * Sends SMS verification codes through the configured messaging provider.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface PhoneVerificationCodeSender {
    /**
     * Sends one verification code to the learner's phone number.
     *
     * @param phoneNumber normalized phone number
     * @param verificationCode generated verification code
     * @param phoneNumberHash protected phone hash for privacy-safe logs
     * @param purpose verification purpose used to choose an approved SMS template
     */
    void send(
            PhoneNumber phoneNumber,
            String verificationCode,
            String phoneNumberHash,
            PhoneVerificationPurpose purpose
    );
}
