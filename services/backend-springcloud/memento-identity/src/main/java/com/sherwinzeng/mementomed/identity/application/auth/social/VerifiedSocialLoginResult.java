package com.sherwinzeng.mementomed.identity.application.auth.social;

import java.util.Objects;

import com.sherwinzeng.mementomed.identity.application.auth.binding.IssuedSocialBindingTicket;
import com.sherwinzeng.mementomed.identity.domain.auth.IssuedLoginTokens;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginPrincipal;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginStatus;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUser;

/**
 * Provider-neutral outcome after a verified social identity enters the Memento Med account flow.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param principal verified provider identity
 * @param user canonical Memento Med user when authentication completed
 * @param status stable social login status
 * @param newUser whether this flow created a canonical user
 * @param tokens issued Memento Med tokens when authentication completed
 * @param bindingTicket one-time ticket when verified phone binding is still required
 */
public record VerifiedSocialLoginResult(
        SocialLoginPrincipal principal,
        IdentityUser user,
        SocialLoginStatus status,
        boolean newUser,
        IssuedLoginTokens tokens,
        IssuedSocialBindingTicket bindingTicket
) {
    /** Creates an authenticated provider-neutral result. */
    public static VerifiedSocialLoginResult authenticated(
            SocialLoginPrincipal principal,
            IdentityUser user,
            boolean newUser,
            IssuedLoginTokens tokens
    ) {
        return new VerifiedSocialLoginResult(
                Objects.requireNonNull(principal, "principal must not be null"),
                Objects.requireNonNull(user, "user must not be null"),
                SocialLoginStatus.APPLICATION_TOKEN_ISSUED,
                newUser,
                Objects.requireNonNull(tokens, "tokens must not be null"),
                null
        );
    }

    /** Creates a result that must complete canonical-phone binding. */
    public static VerifiedSocialLoginResult phoneBindingRequired(
            SocialLoginPrincipal principal,
            IssuedSocialBindingTicket bindingTicket
    ) {
        return new VerifiedSocialLoginResult(
                Objects.requireNonNull(principal, "principal must not be null"),
                null,
                SocialLoginStatus.PHONE_BINDING_REQUIRED,
                false,
                null,
                Objects.requireNonNull(bindingTicket, "bindingTicket must not be null")
        );
    }

    /** Returns whether local application tokens were issued. */
    public boolean applicationTokenIssued() {
        return tokens != null;
    }
}
