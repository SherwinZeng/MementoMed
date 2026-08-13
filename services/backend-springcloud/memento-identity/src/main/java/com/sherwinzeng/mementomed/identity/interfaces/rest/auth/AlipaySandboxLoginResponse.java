package com.sherwinzeng.mementomed.identity.interfaces.rest.auth;

import io.swagger.v3.oas.annotations.media.Schema;

import com.sherwinzeng.mementomed.identity.application.auth.AlipaySandboxLoginResult;
import com.sherwinzeng.mementomed.common.application.i18n.MessageLocalizer;
import com.sherwinzeng.mementomed.identity.domain.auth.IssuedLoginTokens;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginPrincipal;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUser;

/**
 * Response body for Alipay sandbox login verification.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param provider social login provider code
 * @param sandbox whether the sandbox gateway verified the identity
 * @param publicUserId non-sequential Memento Med user identifier exposed to clients
 * @param providerBound whether the provider account is bound to the local identity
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

        @Schema(description = "Public Memento Med user identifier", example = "usr_B9xJ4pYzQb3r7nD2")
        String publicUserId,

        @Schema(description = "Whether this provider account is bound to the local identity", example = "true")
        boolean providerBound,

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
                user.publicUserId(),
                true,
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
