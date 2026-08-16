package com.sherwinzeng.mementomed.identity.interfaces.rest.auth.phone;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

import com.sherwinzeng.mementomed.identity.application.auth.phone.PhoneSmsCodeCommand;
import com.sherwinzeng.mementomed.identity.application.auth.phone.PhoneVerificationPurpose;

/**
 * Request body for sending a phone SMS verification code.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param phoneNumber phone number entered by the learner
 * @param slideVerified whether mobile slide verification succeeded
 * @param purpose verification purpose such as LOGIN or BIND_PHONE
 * @param bindingTicket required ticket when purpose is BIND_PHONE
 */
@Schema(description = "Phone SMS verification code request")
public record PhoneSmsCodeRequest(
        @NotBlank
        @Schema(description = "Phone number entered by the learner", example = "13800138000")
        String phoneNumber,

        @Schema(description = "Whether the mobile slide captcha has succeeded", example = "true")
        boolean slideVerified,

        @Schema(description = "SMS verification purpose", example = "LOGIN", allowableValues = {"LOGIN", "BIND_PHONE"})
        String purpose,

        @Schema(description = "One-time social binding ticket required by BIND_PHONE", nullable = true)
        String bindingTicket
) {
    /**
     * Converts the REST request into an application command.
     *
     * @return phone SMS code command
     */
    public PhoneSmsCodeCommand toCommand() {
        return new PhoneSmsCodeCommand(
                phoneNumber,
                slideVerified,
                PhoneVerificationPurpose.fromNullable(purpose),
                bindingTicket
        );
    }
}
