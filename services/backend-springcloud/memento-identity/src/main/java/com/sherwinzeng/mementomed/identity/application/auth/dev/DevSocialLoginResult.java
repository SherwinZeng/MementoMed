package com.sherwinzeng.mementomed.identity.application.auth.dev;

import java.util.Objects;

import com.sherwinzeng.mementomed.identity.application.auth.binding.IssuedSocialBindingTicket;
import com.sherwinzeng.mementomed.identity.domain.auth.IssuedLoginTokens;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginPrincipal;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginStatus;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUser;

/**
 * Result of a development social identity login.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param principal simulated verified social principal
 * @param user canonical Memento Med user when authentication completed
 * @param status stable authentication status
 * @param applicationTokenIssued whether application tokens were issued
 * @param tokens issued application tokens
 * @param bindingTicket one-time ticket when phone verification is required
 */
public record DevSocialLoginResult(
        SocialLoginPrincipal principal,
        IdentityUser user,
        SocialLoginStatus status,
        boolean applicationTokenIssued,
        IssuedLoginTokens tokens,
        IssuedSocialBindingTicket bindingTicket
) {
    /**
     * Creates an authenticated development social login result.
     */
    public static DevSocialLoginResult authenticated(
            SocialLoginPrincipal principal,
            IdentityUser user,
            IssuedLoginTokens tokens
    ) {
        return new DevSocialLoginResult(
                Objects.requireNonNull(principal, "principal must not be null"),
                Objects.requireNonNull(user, "user must not be null"),
                SocialLoginStatus.APPLICATION_TOKEN_ISSUED,
                true,
                Objects.requireNonNull(tokens, "tokens must not be null"),
                null
        );
    }

    /**
     * Creates a pending result that requires canonical phone verification.
     */
    public static DevSocialLoginResult phoneBindingRequired(
            SocialLoginPrincipal principal,
            IssuedSocialBindingTicket bindingTicket
    ) {
        return new DevSocialLoginResult(
                Objects.requireNonNull(principal, "principal must not be null"),
                null,
                SocialLoginStatus.PHONE_BINDING_REQUIRED,
                false,
                null,
                Objects.requireNonNull(bindingTicket, "bindingTicket must not be null")
        );
    }
}
