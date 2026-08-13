package com.sherwinzeng.mementomed.identity.domain.user;

/**
 * Local account status for a Memento Med identity user.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public enum IdentityAccountStatus {
    /**
     * The user can sign in and access Memento Med.
     */
    ENABLED,

    /**
     * The user account has been administratively disabled.
     */
    DISABLED,

    /**
     * The user account is temporarily locked.
     */
    LOCKED,

    /**
     * The user account has been logically deleted.
     */
    DELETED;

    /**
     * Returns whether this account status can receive new login tokens.
     *
     * @return true when login tokens can be issued
     */
    public boolean canIssueLoginTokens() {
        return this == ENABLED;
    }
}
