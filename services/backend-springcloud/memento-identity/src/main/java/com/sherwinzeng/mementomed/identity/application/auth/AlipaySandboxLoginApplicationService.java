package com.sherwinzeng.mementomed.identity.application.auth;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginPrincipal;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginStatus;

/**
 * Application service for verifying Alipay sandbox login identities.
 *
 * <p>This use case only verifies the Alipay identity for the first iteration. User persistence,
 * account binding, and Memento Med access tokens should be added after the identity schema is
 * finalized.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Service
public class AlipaySandboxLoginApplicationService {
    private final AlipayOAuthGateway alipayOAuthGateway;

    @Autowired
    public AlipaySandboxLoginApplicationService(AlipayOAuthGateway alipayOAuthGateway) {
        this.alipayOAuthGateway = alipayOAuthGateway;
    }

    /**
     * Verifies an Alipay sandbox authorization code and returns the external login identity.
     *
     * @param command sandbox login command
     * @return verified login result without issuing application tokens yet
     */
    public AlipaySandboxLoginResult login(AlipaySandboxLoginCommand command) {
        SocialLoginPrincipal principal = alipayOAuthGateway.exchangeAuthorizationCode(command.authorizationCode());
        return AlipaySandboxLoginResult.verified(principal, SocialLoginStatus.PROVIDER_IDENTITY_VERIFIED);
    }
}
