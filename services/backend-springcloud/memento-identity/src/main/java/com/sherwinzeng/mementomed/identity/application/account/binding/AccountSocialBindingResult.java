package com.sherwinzeng.mementomed.identity.application.account.binding;

import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginProvider;

/**
 * Completed account social binding result.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param provider bound provider
 * @param operation completed operation
 * @param changed whether persistence changed to a new provider identity
 */
public record AccountSocialBindingResult(
        SocialLoginProvider provider,
        AccountSocialBindingOperation operation,
        boolean changed
) {
}
