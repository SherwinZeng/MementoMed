package com.sherwinzeng.mementomed.identity.application.auth.phone;

import com.sherwinzeng.mementomed.identity.domain.auth.IssuedLoginTokens;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginPrincipal;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginStatus;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUser;

/**
 * Authenticated phone verification login result.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param principal verified phone login principal
 * @param user local Memento Med identity user
 * @param newUser whether this login created the local user
 * @param status stable login status
 * @param tokens issued Memento Med token pair
 */
public record PhoneSmsLoginResult(
        SocialLoginPrincipal principal,
        IdentityUser user,
        boolean newUser,
        SocialLoginStatus status,
        IssuedLoginTokens tokens
) {
    /**
     * Creates a successful phone verification login result.
     *
     * @param principal verified phone login principal
     * @param user local Memento Med identity user
     * @param newUser whether this login created the local user
     * @param tokens issued Memento Med token pair
     * @return authenticated phone login result
     */
    public static PhoneSmsLoginResult authenticated(
            SocialLoginPrincipal principal,
            IdentityUser user,
            boolean newUser,
            IssuedLoginTokens tokens
    ) {
        return new PhoneSmsLoginResult(
                principal,
                user,
                newUser,
                SocialLoginStatus.APPLICATION_TOKEN_ISSUED,
                tokens
        );
    }

    /**
     * Indicates whether a Memento Med token pair was issued.
     *
     * @return true when access and refresh tokens were issued
     */
    public boolean applicationTokenIssued() {
        return tokens != null && tokens.accessToken() != null && !tokens.accessToken().isBlank();
    }
}
