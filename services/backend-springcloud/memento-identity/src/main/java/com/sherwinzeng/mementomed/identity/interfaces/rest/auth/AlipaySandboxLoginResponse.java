package com.sherwinzeng.mementomed.identity.interfaces.rest.auth;

import io.swagger.v3.oas.annotations.media.Schema;

import com.sherwinzeng.mementomed.identity.application.auth.AlipaySandboxLoginResult;
import com.sherwinzeng.mementomed.identity.application.common.MessageLocalizer;
import com.sherwinzeng.mementomed.identity.domain.auth.IssuedLoginTokens;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginPrincipal;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUser;

/**
 * Response body for Alipay sandbox login verification.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param provider social login provider code
 * @param sandbox whether the sandbox gateway verified the identity
 * @param providerUserId unique Alipay user identifier
 * @param userId local Memento Med user identifier
 * @param newUser whether this login created a new local user
 * @param status stable login status code
 * @param statusMessage localized login status message
 * @param applicationTokenIssued whether Memento Med issued its own access token
 * @param tokenType token type used in HTTP Authorization headers
 * @param accessToken signed Memento Med access token
 * @param refreshToken raw Memento Med refresh token
 * @param expiresIn access token lifetime in seconds
 * @param refreshExpiresIn refresh token lifetime in seconds
 */
@Schema(description = "Verified Alipay sandbox login response")
public record AlipaySandboxLoginResponse(
        @Schema(description = "Social login provider", example = "ALIPAY")
        String provider,

        @Schema(description = "Whether sandbox mode verified the identity", example = "true")
        boolean sandbox,

        @Schema(description = "Unique Alipay user identifier", example = "2088721052419135")
        String providerUserId,

        @Schema(description = "Local Memento Med user identifier", example = "1934476679474753538")
        Long userId,

        @Schema(description = "Whether this login created a new local Memento Med user", example = "false")
        boolean newUser,

        @Schema(description = "Stable login status code", example = "APPLICATION_TOKEN_ISSUED")
        String status,

        @Schema(description = "Localized login status message", example = "Memento Med login token issued.")
        String statusMessage,

        @Schema(description = "Whether Memento Med application token has been issued", example = "true")
        boolean applicationTokenIssued,

        @Schema(description = "Token type used by Authorization header", example = "Bearer")
        String tokenType,

        @Schema(description = "Signed Memento Med access token")
        String accessToken,

        @Schema(description = "Raw refresh token returned once to the client")
        String refreshToken,

        @Schema(description = "Access token lifetime in seconds", example = "7200")
        long expiresIn,

        @Schema(description = "Refresh token lifetime in seconds", example = "2592000")
        long refreshExpiresIn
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
        IdentityUser user = result.user();
        IssuedLoginTokens tokens = result.tokens();
        return new AlipaySandboxLoginResponse(
                principal.provider().name(),
                principal.sandbox(),
                principal.providerUserId(),
                user.id(),
                result.newUser(),
                result.status().name(),
                messageLocalizer.resolve(result.status().messageKey()),
                result.applicationTokenIssued(),
                tokens.tokenType(),
                tokens.accessToken(),
                tokens.refreshToken(),
                tokens.accessTokenExpiresIn(),
                tokens.refreshTokenExpiresIn()
        );
    }
}
