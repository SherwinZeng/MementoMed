package com.sherwinzeng.mementomed.identity.application.auth;

import java.util.Objects;

import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginPrincipal;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginStatus;

/**
 * Application result returned after verifying an Alipay sandbox login.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param principal verified Alipay identity principal
 * @param status login verification status
 * @param applicationTokenIssued whether Memento Med has issued its own access token
 */
public record AlipaySandboxLoginResult(
        SocialLoginPrincipal principal,
        SocialLoginStatus status,
        boolean applicationTokenIssued
) {
    /**
     * Creates a verified sandbox login result.
     *
     * @param principal verified external identity
     * @param status login verification status
     * @return verified login result
     */
    public static AlipaySandboxLoginResult verified(
            SocialLoginPrincipal principal,
            SocialLoginStatus status
    ) {
        return new AlipaySandboxLoginResult(
                Objects.requireNonNull(principal, "principal must not be null"),
                Objects.requireNonNull(status, "status must not be null"),
                false
        );
    }
}
