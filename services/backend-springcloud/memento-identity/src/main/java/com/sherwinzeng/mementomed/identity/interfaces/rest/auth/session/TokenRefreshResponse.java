package com.sherwinzeng.mementomed.identity.interfaces.rest.auth.session;

import io.swagger.v3.oas.annotations.media.Schema;

import com.sherwinzeng.mementomed.identity.application.auth.session.TokenRefreshResult;
import com.sherwinzeng.mementomed.identity.domain.auth.IssuedLoginTokens;

/**
 * Response containing a newly rotated Memento Med token pair.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param tokenType token type used in the Authorization header
 * @param accessToken newly issued signed access token
 * @param refreshToken newly issued opaque refresh token
 * @param expiresIn access token lifetime in seconds
 * @param refreshExpiresIn refresh token lifetime in seconds
 * @param deviceId public identity device identifier bound to this session
 */
@Schema(description = "Rotated Memento Med token pair")
public record TokenRefreshResponse(
        @Schema(description = "Authorization token type", example = "Bearer")
        String tokenType,

        @Schema(description = "New signed Memento Med access token")
        String accessToken,

        @Schema(description = "New opaque refresh token returned once")
        String refreshToken,

        @Schema(description = "Access token lifetime in seconds", example = "7200")
        long expiresIn,

        @Schema(description = "Refresh token lifetime in seconds", example = "2592000")
        long refreshExpiresIn,

        @Schema(description = "Public identity device identifier", example = "dev_7f31a5b9")
        String deviceId
) {
    /**
     * Builds a REST response from the token rotation result.
     *
     * @param result application token refresh result
     * @return refresh token response
     */
    public static TokenRefreshResponse from(TokenRefreshResult result) {
        IssuedLoginTokens tokens = result.tokens();
        return new TokenRefreshResponse(
                tokens.tokenType(),
                tokens.accessToken(),
                tokens.refreshToken(),
                tokens.accessTokenExpiresIn(),
                tokens.refreshTokenExpiresIn(),
                tokens.deviceId()
        );
    }
}
