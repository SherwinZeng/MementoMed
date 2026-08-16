package com.sherwinzeng.mementomed.identity.application.device;

/**
 * Result returned after sending current-phone verification for device trust.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param sent whether the SMS provider accepted the request
 * @param expiresIn verification-code lifetime in seconds
 * @param retryAfter next allowed send time in seconds
 * @param maskedPhone masked bound phone number
 * @param debugCode optional code exposed only by local development configuration
 */
public record DeviceTrustSmsCodeResult(
        boolean sent,
        long expiresIn,
        long retryAfter,
        String maskedPhone,
        String debugCode
) {
}
