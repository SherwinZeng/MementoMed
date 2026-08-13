package com.sherwinzeng.mementomed.identity.application.auth.phone;

import java.time.Duration;

/**
 * Repository contract for short-lived SMS verification code state.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface PhoneVerificationCodeRepository {
    /**
     * Checks whether the phone number is still inside the SMS send cooldown window.
     *
     * @param phoneNumberHash protected phone number hash
     * @return true when SMS sending should be rejected temporarily
     */
    boolean isSmsSendLocked(String phoneNumberHash);

    /**
     * Starts the SMS send cooldown window for one protected phone number.
     *
     * @param phoneNumberHash protected phone number hash
     * @param ttl cooldown lifetime
     */
    void lockSmsSend(String phoneNumberHash, Duration ttl);

    /**
     * Saves an SMS verification code for one protected phone number.
     *
     * @param phoneNumberHash protected phone number hash
     * @param verificationCode generated SMS verification code
     * @param ttl code lifetime
     */
    void saveSmsCode(String phoneNumberHash, String verificationCode, Duration ttl);

    /**
     * Consumes an SMS verification code when the learner input matches.
     *
     * @param phoneNumberHash protected phone number hash
     * @param verificationCode learner-entered SMS verification code
     * @return true when the SMS code is valid
     */
    boolean consumeSmsCode(String phoneNumberHash, String verificationCode);
}
