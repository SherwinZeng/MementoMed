package com.sherwinzeng.mementomed.identity.interfaces.rest.account.binding;

import java.util.Locale;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

import com.sherwinzeng.mementomed.identity.application.account.binding.AccountSocialAuthorizationCommand;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginProvider;

/**
 * Request for authorizing a social provider before account binding.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param provider external social provider code
 * @param authorizationCode OAuth2 authorization code or development nonce
 * @param developmentSimulation whether local provider simulation is requested
 * @param identityToken optional signed identity token required by Apple
 * @param rawNonce optional original nonce required by Apple
 * @param givenName optional first-authorization Apple given name
 * @param familyName optional first-authorization Apple family name
 */
@Schema(description = "Authenticated social provider authorization request")
public record AccountSocialAuthorizationRequest(
        @NotBlank
        @Schema(description = "External provider code", example = "ALIPAY")
        String provider,

        @NotBlank
        @Schema(description = "Provider authorization code")
        String authorizationCode,

        @Schema(description = "Development-only provider simulation", example = "true")
        boolean developmentSimulation,

        @Schema(description = "Signed provider identity token required by Apple", nullable = true)
        String identityToken,

        @Schema(description = "Original Apple nonce", nullable = true)
        String rawNonce,

        @Schema(description = "First-authorization Apple given name", nullable = true)
        String givenName,

        @Schema(description = "First-authorization Apple family name", nullable = true)
        String familyName
) {
    /** Converts the transport request into an application command. */
    public AccountSocialAuthorizationCommand toCommand() {
        return new AccountSocialAuthorizationCommand(
                SocialLoginProvider.valueOf(provider.trim().toUpperCase(Locale.ROOT)),
                authorizationCode,
                developmentSimulation,
                identityToken,
                rawNonce,
                givenName,
                familyName
        );
    }
}
