package com.sherwinzeng.mementomed.identity.interfaces.rest.account.binding;

import io.swagger.v3.oas.annotations.media.Schema;

import com.sherwinzeng.mementomed.identity.application.account.binding.AccountSocialAuthorizationResult;

/**
 * Response issued after provider authorization succeeds.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param provider authorized provider
 * @param operation BIND or REBIND
 * @param bindingTicket one-time phone verification ticket
 * @param expiresIn ticket lifetime in seconds
 * @param maskedPhoneNumber masked current account phone number
 */
@Schema(description = "Social account authorization result")
public record AccountSocialAuthorizationResponse(
        String provider,
        String operation,
        String bindingTicket,
        long expiresIn,
        String maskedPhoneNumber
) {
    /** Builds a REST response from the application result. */
    public static AccountSocialAuthorizationResponse from(AccountSocialAuthorizationResult result) {
        return new AccountSocialAuthorizationResponse(
                result.provider().name(),
                result.operation().name(),
                result.bindingTicket(),
                result.expiresIn(),
                result.maskedPhoneNumber()
        );
    }
}
