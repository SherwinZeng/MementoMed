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
     * WeChat account authorization for mobile learners.
     */
    WECHAT,

    /**
     * QQ account authorization for learners who use Tencent identities.
     */
    QQ,

    /**
     * Sign in with Apple identity for iOS learners.
     */
    APPLE,

    /**
     * Local development login for simulator and frontend integration.
     */
    DEV
}
