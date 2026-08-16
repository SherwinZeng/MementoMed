package com.sherwinzeng.mementomed.identity.application.auth.apple;

import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sherwinzeng.mementomed.identity.application.auth.social.VerifiedSocialLoginApplicationService;
import com.sherwinzeng.mementomed.identity.application.auth.social.VerifiedSocialLoginCommand;
import com.sherwinzeng.mementomed.identity.application.auth.social.VerifiedSocialLoginResult;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginPrincipal;

/**
 * Enters a cryptographically verified Apple identity into the canonical social login flow.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Service
public class AppleLoginApplicationService {
    private final AppleOAuthGateway appleOAuthGateway;
    private final VerifiedSocialLoginApplicationService verifiedSocialLoginService;

    @Autowired
    public AppleLoginApplicationService(
            AppleOAuthGateway appleOAuthGateway,
            VerifiedSocialLoginApplicationService verifiedSocialLoginService
    ) {
        this.appleOAuthGateway = Objects.requireNonNull(appleOAuthGateway, "appleOAuthGateway must not be null");
        this.verifiedSocialLoginService = Objects.requireNonNull(
                verifiedSocialLoginService,
                "verifiedSocialLoginService must not be null"
        );
    }

    /** Verifies Apple authorization and returns a local session or mandatory-phone challenge. */
    public VerifiedSocialLoginResult login(AppleLoginCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        SocialLoginPrincipal principal = appleOAuthGateway.authenticate(command.authorizationGrant());
        return verifiedSocialLoginService.login(
                principal,
                new VerifiedSocialLoginCommand(
                        command.clientType(),
                        command.installationId(),
                        command.deviceName()
                )
        );
    }
}
