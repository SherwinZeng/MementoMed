package com.sherwinzeng.mementomed.identity.interfaces.rest.account.binding;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

import com.sherwinzeng.mementomed.identity.application.account.binding.AccountSocialBindingConfirmCommand;

/**
 * Request for confirming a social account binding or replacement.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param bindingTicket authenticated account binding ticket
 * @param verificationCode SMS verification code
 */
@Schema(description = "Social account binding confirmation request")
public record AccountSocialBindingConfirmRequest(
        @NotBlank String bindingTicket,
        @NotBlank String verificationCode
) {
    /** Converts the transport request into an application command. */
    public AccountSocialBindingConfirmCommand toCommand() {
        return new AccountSocialBindingConfirmCommand(bindingTicket, verificationCode);
    }
}
