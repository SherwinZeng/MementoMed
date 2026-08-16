package com.sherwinzeng.mementomed.identity.interfaces.rest.account.device;

import io.swagger.v3.oas.annotations.media.Schema;

import com.sherwinzeng.mementomed.identity.application.device.DeviceTrustSmsCodeResult;

/**
 * Response after sending trusted-device phone verification.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Schema(description = "Trusted-device SMS verification result")
public record DeviceTrustSmsCodeResponse(
        boolean sent,
        long expiresIn,
        long retryAfter,
        String maskedPhone,
        String debugCode
) {
    /** Converts the application result to a REST response. */
    public static DeviceTrustSmsCodeResponse from(DeviceTrustSmsCodeResult result) {
        return new DeviceTrustSmsCodeResponse(
                result.sent(),
                result.expiresIn(),
                result.retryAfter(),
                result.maskedPhone(),
                result.debugCode()
        );
    }
}
