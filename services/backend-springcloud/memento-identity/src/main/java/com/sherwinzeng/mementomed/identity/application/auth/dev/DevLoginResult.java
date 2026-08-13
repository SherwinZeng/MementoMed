package com.sherwinzeng.mementomed.identity.application.auth.dev;

import java.util.Objects;

import com.sherwinzeng.mementomed.identity.domain.auth.IssuedLoginTokens;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginPrincipal;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginStatus;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUser;

/**
 * Application result returned after a local development login.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param principal development login principal
 * @param user local Memento Med user
 * @param status login verification status
 * @param newUser whether this login created a new local account
 * @param applicationTokenIssued whether Memento Med has issued its own access token
 * @param tokens issued Memento Med login tokens
 */
public record DevLoginResult(
        SocialLoginPrincipal principal,
        IdentityUser user,
        SocialLoginStatus status,
        boolean newUser,
        boolean applicationTokenIssued,
        IssuedLoginTokens tokens
) {
    /**
     * Creates an authenticated development login result.
     *
     * @param principal development login principal
     * @param user local Memento Med user
     * @param newUser whether this login created a new local account
     * @param tokens issued Memento Med login tokens
     * @return authenticated development login result
     */
    public static DevLoginResult authenticated(
            SocialLoginPrincipal principal,
            IdentityUser user,
            boolean newUser,
            IssuedLoginTokens tokens
    ) {
        return new DevLoginResult(
                Objects.requireNonNull(principal, "principal must not be null"),
                Objects.requireNonNull(user, "user must not be null"),
                SocialLoginStatus.APPLICATION_TOKEN_ISSUED,
                newUser,
                true,
                Objects.requireNonNull(tokens, "tokens must not be null")
        );
    }
}
