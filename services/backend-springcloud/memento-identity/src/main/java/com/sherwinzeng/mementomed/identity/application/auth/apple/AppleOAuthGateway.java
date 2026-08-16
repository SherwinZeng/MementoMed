package com.sherwinzeng.mementomed.identity.application.auth.apple;

import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginPrincipal;

/**
 * Application port for validating native Sign in with Apple authorization.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface AppleOAuthGateway {
    /**
     * Validates the signed identity token and exchanges the single-use authorization code.
     *
     * @param grant native Apple authorization proof
     * @return verified Apple social identity
     */
    SocialLoginPrincipal authenticate(AppleAuthorizationGrant grant);
}
