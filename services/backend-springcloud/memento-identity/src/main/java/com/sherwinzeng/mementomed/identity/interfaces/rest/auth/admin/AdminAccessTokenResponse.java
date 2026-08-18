package com.sherwinzeng.mementomed.identity.interfaces.rest.auth.admin;

import io.swagger.v3.oas.annotations.media.Schema;

import com.sherwinzeng.mementomed.identity.application.auth.dev.DevLoginResult;
import com.sherwinzeng.mementomed.identity.domain.auth.IssuedLoginTokens;

/**
 * Short-lived administration access token response that deliberately omits refresh credentials.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param tokenType authorization header token type
 * @param accessToken signed administration access token
 * @param expiresIn access token lifetime in seconds
 * @param deviceId public administration workstation identifier
 */
@Schema(description = "Gateway-authorized administration access token")
public record AdminAccessTokenResponse(
        String tokenType,
        String accessToken,
        long expiresIn,
        String deviceId
) {
    /**
     * Exposes only the access credential required by the administration browser session.
     *
     * @param result issued development administration login
     * @return response without the refresh credential
     */
    public static AdminAccessTokenResponse from(DevLoginResult result) {
        IssuedLoginTokens tokens = result.tokens();
        return new AdminAccessTokenResponse(
                tokens.tokenType(),
                tokens.accessToken(),
                tokens.accessTokenExpiresIn(),
                tokens.deviceId()
        );
    }
}
