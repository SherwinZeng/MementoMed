package com.sherwinzeng.mementomed.identity.application.auth;

import java.time.Instant;

import com.sherwinzeng.mementomed.identity.domain.auth.IdentityClientType;
import com.sherwinzeng.mementomed.identity.domain.auth.IssuedLoginTokens;
import com.sherwinzeng.mementomed.identity.domain.auth.RefreshTokenSession;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginPrincipal;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUser;

/**
 * Deterministic token issuer shared by identity application service tests.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public class FixedLoginTokenIssuer implements LoginTokenIssuer {
    @Override
    public IssuedLoginTokens issue(
            IdentityUser user,
            SocialLoginPrincipal principal,
            IdentityClientType clientType,
            String deviceId,
            Instant issuedAt
    ) {
        return tokens(deviceId, issuedAt);
    }

    @Override
    public IssuedLoginTokens renew(
            IdentityUser user,
            RefreshTokenSession refreshTokenSession,
            Instant issuedAt
    ) {
        return tokens(refreshTokenSession.deviceId(), issuedAt);
    }

    private IssuedLoginTokens tokens(String deviceId, Instant issuedAt) {
        return new IssuedLoginTokens(
                "Bearer",
                "access-token",
                "refresh-token",
                "refresh-token-id",
                "refresh-token-hash",
                deviceId,
                7200L,
                2592000L,
                issuedAt,
                issuedAt.plusSeconds(7200L),
                issuedAt.plusSeconds(2592000L)
        );
    }
}
