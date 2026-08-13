package com.sherwinzeng.mementomed.identity.application.auth.alipay;

import java.util.Objects;

import com.sherwinzeng.mementomed.identity.domain.auth.IssuedLoginTokens;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginPrincipal;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginStatus;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUser;

/**
 * Application result returned after verifying an Alipay sandbox login.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param principal verified Alipay identity principal
 * @param user local Memento Med user
 * @param status login verification status
 * @param newUser whether this login created a new local account
 * @param applicationTokenIssued whether Memento Med has issued its own access token
 * @param tokens issued Memento Med login tokens
 */
public record AlipaySandboxLoginResult(
        SocialLoginPrincipal principal,
        IdentityUser user,
        SocialLoginStatus status,
        boolean newUser,
        boolean applicationTokenIssued,
        IssuedLoginTokens tokens
) {
    /**
     * Creates an authenticated sandbox login result.
     *
     * @param principal verified external identity
     * @param user local Memento Med user
     * @param newUser whether this login created a new local account
     * @param tokens issued Memento Med login tokens
     * @return authenticated login result
     */
    public static AlipaySandboxLoginResult authenticated(
            SocialLoginPrincipal principal,
            IdentityUser user,
            boolean newUser,
            IssuedLoginTokens tokens
    ) {
        return new AlipaySandboxLoginResult(
                Objects.requireNonNull(principal, "principal must not be null"),
                Objects.requireNonNull(user, "user must not be null"),
                SocialLoginStatus.APPLICATION_TOKEN_ISSUED,
                newUser,
                true,
                Objects.requireNonNull(tokens, "tokens must not be null")
        );
    }
}
