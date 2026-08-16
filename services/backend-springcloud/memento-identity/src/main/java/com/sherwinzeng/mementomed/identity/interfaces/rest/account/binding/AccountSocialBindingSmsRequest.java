package com.sherwinzeng.mementomed.identity.interfaces.rest.account.binding;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

import com.sherwinzeng.mementomed.identity.application.account.binding.AccountSocialBindingSmsCommand;

/**
 * Request for current-phone verification during social account binding.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param bindingTicket authenticated account binding ticket
 * @param slideVerified whether mobile slide verification succeeded
 */
@Schema(description = "Current-phone SMS request for social account binding")
public record AccountSocialBindingSmsRequest(
        @NotBlank String bindingTicket,
        boolean slideVerified
) {
    /** Converts the transport request into an application command. */
    public AccountSocialBindingSmsCommand toCommand() {
        return new AccountSocialBindingSmsCommand(bindingTicket, slideVerified);
    }
}
