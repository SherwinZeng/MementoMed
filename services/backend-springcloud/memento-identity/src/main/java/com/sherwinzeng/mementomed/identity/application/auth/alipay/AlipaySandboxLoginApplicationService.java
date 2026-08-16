package com.sherwinzeng.mementomed.identity.application.auth.alipay;

import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sherwinzeng.mementomed.identity.application.auth.social.VerifiedSocialLoginApplicationService;
import com.sherwinzeng.mementomed.identity.application.auth.social.VerifiedSocialLoginCommand;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginPrincipal;

/**
 * Verifies an Alipay authorization before entering the shared social account flow.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Service
public class AlipaySandboxLoginApplicationService {
    private final AlipayOAuthGateway alipayOAuthGateway;
    private final VerifiedSocialLoginApplicationService verifiedSocialLoginService;

    @Autowired
    public AlipaySandboxLoginApplicationService(
            AlipayOAuthGateway alipayOAuthGateway,
            VerifiedSocialLoginApplicationService verifiedSocialLoginService
    ) {
        this.alipayOAuthGateway = Objects.requireNonNull(alipayOAuthGateway, "alipayOAuthGateway must not be null");
        this.verifiedSocialLoginService = Objects.requireNonNull(
                verifiedSocialLoginService,
                "verifiedSocialLoginService must not be null"
        );
    }

    /**
     * Verifies an Alipay sandbox code and resolves the canonical local account.
     *
     * @param command sandbox login command
     * @return authenticated result or mandatory-phone challenge
     */
    public AlipaySandboxLoginResult login(AlipaySandboxLoginCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        SocialLoginPrincipal principal = alipayOAuthGateway.exchangeAuthorizationCode(command.authorizationCode());
        return AlipaySandboxLoginResult.from(verifiedSocialLoginService.login(
                principal,
                new VerifiedSocialLoginCommand(
                        command.clientType(),
                        command.deviceId(),
                        command.deviceName()
                )
        ));
    }
}
