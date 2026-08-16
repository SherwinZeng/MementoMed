package com.sherwinzeng.mementomed.identity.application.account.binding;

/**
 * Opaque account binding ticket returned after provider authorization.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param value client-visible ticket value
 * @param expiresIn ticket lifetime in seconds
 */
public record IssuedAccountSocialBindingTicket(String value, long expiresIn) {
}
