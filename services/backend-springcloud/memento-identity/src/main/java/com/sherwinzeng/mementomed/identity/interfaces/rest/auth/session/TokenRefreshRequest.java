package com.sherwinzeng.mementomed.identity.interfaces.rest.auth.session;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import com.sherwinzeng.mementomed.identity.application.auth.session.TokenRefreshCommand;

/**
 * Request for rotating one Memento Med refresh token.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param refreshToken raw refresh token returned by the previous login or refresh
 * @param deviceId optional installation identifier bound to the login session
 */
@Schema(description = "Refresh token rotation request")
public record TokenRefreshRequest(
        @NotBlank
        @Schema(description = "Raw refresh token returned by Memento Med")
        String refreshToken,

        @Size(max = 128)
        @Schema(description = "Client installation identifier", example = "memento-med-mobile-dev")
        String deviceId
) {
    /**
     * Converts the transport request into an application command.
     *
     * @return token refresh command
     */
    public TokenRefreshCommand toCommand() {
        return new TokenRefreshCommand(refreshToken, deviceId);
    }
}
