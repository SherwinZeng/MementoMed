package com.sherwinzeng.mementomed.identity.domain.auth;

/**
 * Third-party login providers supported by the Memento Med identity context.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public enum SocialLoginProvider {
    /**
     * Phone number verification code login for app, H5, and future PC clients.
     */
    PHONE,

    /**
     * Alipay account authorization for Chinese medical learners.
     */
    ALIPAY,

    /**
     * Local development login for simulator and frontend integration.
     */
    DEV
}
