package com.sherwinzeng.mementomed.identity.interfaces.rest.auth.common;

import io.swagger.v3.oas.annotations.media.Schema;

import com.sherwinzeng.mementomed.common.application.i18n.MessageLocalizer;
import com.sherwinzeng.mementomed.identity.application.auth.alipay.AlipaySandboxLoginResult;
import com.sherwinzeng.mementomed.identity.application.auth.dev.DevLoginResult;
import com.sherwinzeng.mementomed.identity.application.auth.dev.DevSocialLoginResult;
import com.sherwinzeng.mementomed.identity.application.auth.phone.PhoneSmsLoginResult;
import com.sherwinzeng.mementomed.identity.application.auth.social.VerifiedSocialLoginResult;
import com.sherwinzeng.mementomed.identity.domain.auth.IssuedLoginTokens;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginPrincipal;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUser;

/**
 * Response body for authenticated identity login token issuing.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param provider login provider code
 * @param sandbox whether this login belongs to a sandbox or development environment
 * @param publicUserId non-sequential Memento Med user identifier exposed to clients
 * @param providerBound whether an external provider account is bound to the local identity
 * @param newUser whether this login created a new local user
 * @param status stable login status code
 * @param statusMessage localized login status message
 * @param applicationTokenIssued whether Memento Med issued its own access token
 * @param tokenType token type used in HTTP Authorization headers
 * @param accessToken signed Memento Med access token
 * @param refreshToken raw Memento Med refresh token
 * @param expiresIn access token lifetime in seconds
 * @param refreshExpiresIn refresh token lifetime in seconds
 * @param deviceId public identity device identifier bound to this session
 * @param bindingTicket one-time ticket when phone binding is required
 * @param bindingExpiresIn phone binding ticket lifetime in seconds
 */
@Schema(description = "Issued Memento Med login token response")
public record IdentityLoginTokenResponse(
        @Schema(description = "Login provider", example = "DEV")
        String provider,

        @Schema(description = "Whether this login belongs to a sandbox or development environment", example = "true")
        boolean sandbox,

        @Schema(description = "Public Memento Med user identifier", example = "usr_dev_mingming")
        String publicUserId,

        @Schema(description = "Whether an external provider account is bound to the local identity", example = "false")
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
        long refreshExpiresIn,

        @Schema(description = "Public identity device identifier", example = "dev_7f31a5b9")
        String deviceId,

        @Schema(description = "Opaque one-time ticket used to complete mandatory phone binding", nullable = true)
        String bindingTicket,

        @Schema(description = "Phone binding ticket lifetime in seconds", example = "300")
        long bindingExpiresIn
) {
    /** Builds a REST response from the provider-neutral verified social flow. */
    public static IdentityLoginTokenResponse fromVerifiedSocial(
            VerifiedSocialLoginResult result,
            MessageLocalizer messageLocalizer
    ) {
        if (!result.applicationTokenIssued()) {
            return new IdentityLoginTokenResponse(
                    result.principal().provider().name(),
                    result.principal().sandbox(),
                    null,
                    false,
                    false,
                    result.status().name(),
                    messageLocalizer.resolve(result.status().messageKey()),
                    false,
                    null,
                    null,
                    null,
                    0L,
                    0L,
                    null,
                    result.bindingTicket().token(),
                    result.bindingTicket().expiresIn()
            );
        }
        return from(
                result.principal(),
                result.user(),
                true,
                result.newUser(),
                result.status().name(),
                messageLocalizer.resolve(result.status().messageKey()),
                true,
                result.tokens()
        );
    }

    /**
     * Builds a REST response from an Alipay sandbox login result.
     *
     * @param result Alipay sandbox login result
     * @param messageLocalizer backend i18n message resolver
     * @return REST response body
     */
    public static IdentityLoginTokenResponse fromAlipaySandbox(
            AlipaySandboxLoginResult result,
            MessageLocalizer messageLocalizer
    ) {
        if (!result.applicationTokenIssued()) {
            return new IdentityLoginTokenResponse(
                    result.principal().provider().name(),
                    result.principal().sandbox(),
                    null,
                    false,
                    false,
                    result.status().name(),
                    messageLocalizer.resolve(result.status().messageKey()),
                    false,
                    null,
                    null,
                    null,
                    0L,
                    0L,
                    null,
                    result.bindingTicket().token(),
                    result.bindingTicket().expiresIn()
            );
        }
        return from(result.principal(), result.user(), true, result.newUser(),
                result.status().name(), messageLocalizer.resolve(result.status().messageKey()),
                result.applicationTokenIssued(), result.tokens());
    }

    /**
     * Builds a REST response from a development login result.
     *
     * @param result development login result
     * @param messageLocalizer backend i18n message resolver
     * @return REST response body
     */
    public static IdentityLoginTokenResponse fromDevelopment(
            DevLoginResult result,
            MessageLocalizer messageLocalizer
    ) {
        return from(result.principal(), result.user(), false, result.newUser(),
                result.status().name(), messageLocalizer.resolve(result.status().messageKey()),
                result.applicationTokenIssued(), result.tokens());
    }

    /**
     * Builds a REST response from a development social login result.
     *
     * @param result development social login result
     * @param messageLocalizer backend i18n message resolver
     * @return authenticated response or phone binding challenge
     */
    public static IdentityLoginTokenResponse fromDevelopmentSocial(
            DevSocialLoginResult result,
            MessageLocalizer messageLocalizer
    ) {
        if (!result.applicationTokenIssued()) {
            return new IdentityLoginTokenResponse(
                    result.principal().provider().name(),
                    true,
                    null,
                    false,
                    false,
                    result.status().name(),
                    messageLocalizer.resolve(result.status().messageKey()),
                    false,
                    null,
                    null,
                    null,
                    0L,
                    0L,
                    null,
                    result.bindingTicket().token(),
                    result.bindingTicket().expiresIn()
            );
        }
        return from(
                result.principal(),
                result.user(),
                true,
                false,
                result.status().name(),
                messageLocalizer.resolve(result.status().messageKey()),
                true,
                result.tokens()
        );
    }

    /**
     * Builds a REST response from a phone SMS verification login result.
     *
     * @param result phone SMS login result
     * @param messageLocalizer backend i18n message resolver
     * @return REST response body
     */
    public static IdentityLoginTokenResponse fromPhoneSms(
            PhoneSmsLoginResult result,
            MessageLocalizer messageLocalizer
    ) {
        return from(result.principal(), result.user(), true, result.newUser(),
                result.status().name(), messageLocalizer.resolve(result.status().messageKey()),
                result.applicationTokenIssued(), result.tokens());
    }

    private static IdentityLoginTokenResponse from(
            SocialLoginPrincipal principal,
            IdentityUser user,
            boolean providerBound,
            boolean newUser,
            String status,
            String statusMessage,
            boolean applicationTokenIssued,
            IssuedLoginTokens tokens
    ) {
        return new IdentityLoginTokenResponse(
                principal.provider().name(),
                principal.sandbox(),
                user.publicUserId(),
                providerBound,
                newUser,
                status,
                statusMessage,
                applicationTokenIssued,
                tokens.tokenType(),
                tokens.accessToken(),
                tokens.refreshToken(),
                tokens.accessTokenExpiresIn(),
                tokens.refreshTokenExpiresIn(),
                tokens.deviceId(),
                null,
                0L
        );
    }
}
