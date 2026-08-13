package com.sherwinzeng.mementomed.identity.domain.auth;

/**
 * Login verification states exposed by identity authentication use cases.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public enum SocialLoginStatus {
    /**
     * The external provider has verified the learner identity, but local account issuing is pending.
     */
    PROVIDER_IDENTITY_VERIFIED("identity.auth.alipay.sandbox-login.verified");

    private final String messageKey;

    SocialLoginStatus(String messageKey) {
        this.messageKey = messageKey;
    }

    /**
     * Returns the i18n key for this login status.
     *
     * @return status message key
     */
    public String messageKey() {
        return messageKey;
    }
}
