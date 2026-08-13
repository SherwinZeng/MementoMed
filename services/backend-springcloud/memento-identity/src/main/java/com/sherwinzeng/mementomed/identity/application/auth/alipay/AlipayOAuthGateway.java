package com.sherwinzeng.mementomed.identity.application.auth.alipay;

import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginPrincipal;

/**
 * Application port for exchanging Alipay authorization codes into verified identity principals.
 *
 * <p>The identity domain depends on this port so Alipay SDK details remain isolated in the
 * infrastructure layer.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface AlipayOAuthGateway {
    /**
     * Exchanges one Alipay authorization code for a verified Alipay identity.
     *
     * @param authorizationCode authorization code returned by Alipay SDK or OAuth redirect
     * @return verified social login principal
     */
    SocialLoginPrincipal exchangeAuthorizationCode(String authorizationCode);
}
