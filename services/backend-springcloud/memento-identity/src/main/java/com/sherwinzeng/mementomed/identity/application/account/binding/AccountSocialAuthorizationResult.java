package com.sherwinzeng.mementomed.identity.application.account.binding;

import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginProvider;

/**
 * Result returned after provider authorization succeeds.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param provider authorized provider
 * @param operation binding or rebinding operation
 * @param bindingTicket one-time ticket awaiting phone verification
 * @param expiresIn ticket lifetime in seconds
 * @param maskedPhoneNumber masked current account phone number
 */
public record AccountSocialAuthorizationResult(
        SocialLoginProvider provider,
        AccountSocialBindingOperation operation,
        String bindingTicket,
        long expiresIn,
        String maskedPhoneNumber
) {
}
