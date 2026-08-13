package com.sherwinzeng.mementomed.identity.interfaces.rest.auth;

import io.swagger.v3.oas.annotations.media.Schema;

import com.sherwinzeng.mementomed.identity.application.auth.AlipaySandboxLoginResult;
import com.sherwinzeng.mementomed.identity.application.common.MessageLocalizer;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginPrincipal;

/**
 * Response body for Alipay sandbox login verification.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param provider social login provider code
 * @param sandbox whether the sandbox gateway verified the identity
 * @param providerUserId unique Alipay user identifier
 * @param status stable login status code
 * @param statusMessage localized login status message
 * @param providerAccessTokenExpiresIn provider access token lifetime in seconds
 * @param providerRefreshTokenExpiresIn provider refresh token lifetime in seconds
 * @param applicationTokenIssued whether Memento Med issued its own access token
 */
@Schema(description = "Verified Alipay sandbox login response")
public record AlipaySandboxLoginResponse(
        @Schema(description = "Social login provider", example = "ALIPAY")
        String provider,

        @Schema(description = "Whether sandbox mode verified the identity", example = "true")
        boolean sandbox,

        @Schema(description = "Unique Alipay user identifier", example = "2088721052419135")
        String providerUserId,

        @Schema(description = "Stable login status code", example = "PROVIDER_IDENTITY_VERIFIED")
        String status,

        @Schema(description = "Localized login status message", example = "Alipay sandbox identity verified.")
        String statusMessage,

        @Schema(description = "Provider access token lifetime in seconds", example = "300")
        long providerAccessTokenExpiresIn,

        @Schema(description = "Provider refresh token lifetime in seconds", example = "300")
        long providerRefreshTokenExpiresIn,

        @Schema(description = "Whether Memento Med application token has been issued", example = "false")
        boolean applicationTokenIssued
) {
    /**
     * Builds a REST response from an application login result.
     *
     * @param result application login result
     * @param messageLocalizer backend i18n message resolver
     * @return REST response body
     */
    public static AlipaySandboxLoginResponse from(
            AlipaySandboxLoginResult result,
            MessageLocalizer messageLocalizer
    ) {
        SocialLoginPrincipal principal = result.principal();
        return new AlipaySandboxLoginResponse(
                principal.provider().name(),
                principal.sandbox(),
                principal.providerUserId(),
                result.status().name(),
                messageLocalizer.resolve(result.status().messageKey()),
                principal.accessTokenExpiresIn(),
                principal.refreshTokenExpiresIn(),
                result.applicationTokenIssued()
        );
    }
}
