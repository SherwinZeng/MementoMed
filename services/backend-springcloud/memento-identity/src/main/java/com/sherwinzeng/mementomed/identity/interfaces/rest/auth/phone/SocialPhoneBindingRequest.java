package com.sherwinzeng.mementomed.identity.interfaces.rest.auth.phone;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

import com.sherwinzeng.mementomed.identity.application.auth.binding.SocialPhoneBindingCommand;

/**
 * Request body for completing mandatory phone binding after first social login.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param bindingTicket opaque one-time ticket returned by social OAuth verification
 * @param phoneNumber phone number verified as the canonical account identity
 * @param verificationCode code sent using phone binding template 100004
 */
@Schema(description = "Mandatory phone binding request after first social login")
public record SocialPhoneBindingRequest(
        @NotBlank
        @Schema(description = "Opaque one-time social binding ticket")
        String bindingTicket,

        @NotBlank
        @Schema(description = "Phone number entered by the learner", example = "13800138000")
        String phoneNumber,

        @NotBlank
        @Schema(description = "SMS code sent with binding template 100004", example = "123456")
        String verificationCode
) {
    /**
     * Converts the REST request into an application command.
     *
     * @return social phone binding command
     */
    public SocialPhoneBindingCommand toCommand() {
        return new SocialPhoneBindingCommand(bindingTicket, phoneNumber, verificationCode);
    }
}
