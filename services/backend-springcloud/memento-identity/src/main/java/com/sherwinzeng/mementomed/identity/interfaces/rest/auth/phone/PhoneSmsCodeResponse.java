package com.sherwinzeng.mementomed.identity.interfaces.rest.auth.phone;

import io.swagger.v3.oas.annotations.media.Schema;

import com.sherwinzeng.mementomed.identity.application.auth.phone.PhoneSmsCodeResult;

/**
 * Response body for a phone SMS verification code send attempt.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param sent whether the SMS send request was accepted
 * @param expiresIn SMS verification code lifetime in seconds
 * @param retryAfter minimum seconds before sending the next code
 * @param debugCode development-only verification code when explicitly enabled
 */
@Schema(description = "Phone SMS verification code response")
public record PhoneSmsCodeResponse(
        @Schema(description = "Whether the SMS send request was accepted", example = "true")
        boolean sent,

        @Schema(description = "SMS verification code lifetime in seconds", example = "300")
        long expiresIn,

        @Schema(description = "Minimum seconds before sending the next code", example = "60")
        long retryAfter,

        @Schema(description = "Development-only verification code when explicitly enabled")
        String debugCode
) {
    /**
     * Builds a REST response from the application result.
     *
     * @param result phone SMS code result
     * @return REST response body
     */
    public static PhoneSmsCodeResponse from(PhoneSmsCodeResult result) {
        return new PhoneSmsCodeResponse(
                result.sent(),
                result.expiresIn(),
                result.retryAfter(),
                result.debugCode()
        );
    }
}
