package com.sherwinzeng.mementomed.identity.application.auth.phone;

/**
 * Result returned after an SMS verification code send attempt.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param sent whether the SMS send request was accepted
 * @param expiresIn SMS verification code lifetime in seconds
 * @param retryAfter minimum seconds before sending the next code
 * @param debugCode development-only verification code returned when enabled
 */
public record PhoneSmsCodeResult(
        boolean sent,
        long expiresIn,
        long retryAfter,
        String debugCode
) {
}
