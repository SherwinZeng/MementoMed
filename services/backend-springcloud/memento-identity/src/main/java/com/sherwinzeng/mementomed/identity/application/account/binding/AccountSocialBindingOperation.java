package com.sherwinzeng.mementomed.identity.application.account.binding;

/**
 * Account-level social identity operation selected from current binding state.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public enum AccountSocialBindingOperation {
    /** Adds the first identity for a social provider. */
    BIND,

    /** Replaces the active identity for an already-bound social provider. */
    REBIND
}
