package com.sherwinzeng.mementomed.identity.interfaces.rest.account.binding;

import io.swagger.v3.oas.annotations.media.Schema;

import com.sherwinzeng.mementomed.identity.application.account.binding.AccountSocialBindingResult;

/**
 * Response returned after account social binding completes.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param provider bound provider
 * @param operation completed operation
 * @param bound whether the provider is now bound
 * @param changed whether a new provider identity replaced persistence state
 */
@Schema(description = "Completed social account binding result")
public record AccountSocialBindingResponse(
        String provider,
        String operation,
        boolean bound,
        boolean changed
) {
    /** Builds a REST response from the application result. */
    public static AccountSocialBindingResponse from(AccountSocialBindingResult result) {
        return new AccountSocialBindingResponse(
                result.provider().name(),
                result.operation().name(),
                true,
                result.changed()
        );
    }
}
