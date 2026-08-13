package com.sherwinzeng.mementomed.identity.application.auth;

import java.time.Instant;

import com.sherwinzeng.mementomed.identity.domain.auth.IdentityClientType;
import com.sherwinzeng.mementomed.identity.domain.auth.IssuedLoginTokens;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginPrincipal;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUser;

/**
 * Application port for issuing Memento Med login tokens.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface LoginTokenIssuer {
    /**
     * Issues an access token and refresh token for one authenticated local user.
     *
     * @param user local Memento Med user
     * @param principal verified third-party login principal
     * @param clientType client surface that requested login
     * @param issuedAt issuing time
     * @return issued login tokens
     */
    IssuedLoginTokens issue(
            IdentityUser user,
            SocialLoginPrincipal principal,
            IdentityClientType clientType,
            Instant issuedAt
    );
}
