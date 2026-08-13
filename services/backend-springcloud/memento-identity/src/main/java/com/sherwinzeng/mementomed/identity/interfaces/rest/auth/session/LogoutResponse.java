package com.sherwinzeng.mementomed.identity.interfaces.rest.auth.session;

import io.swagger.v3.oas.annotations.media.Schema;

import com.sherwinzeng.mementomed.identity.application.auth.session.LogoutResult;
import com.sherwinzeng.mementomed.identity.application.auth.session.LogoutScope;

/**
 * Response body for current-device logout.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param logoutAccepted whether the identity service accepted the logout request
 * @param refreshTokenRevoked whether an active refresh token was revoked
 * @param logoutScope logout scope applied by the identity service
 */
@Schema(description = "Memento Med logout response")
public record LogoutResponse(
        @Schema(description = "Whether logout request was accepted", example = "true")
        boolean logoutAccepted,

        @Schema(description = "Whether an active refresh token was revoked", example = "true")
        boolean refreshTokenRevoked,

        @Schema(description = "Logout scope applied by the identity service", example = "CURRENT_DEVICE")
        LogoutScope logoutScope
) {
    /**
     * Converts an application logout result into a REST response.
     *
     * @param result logout result
     * @return logout response
     */
    public static LogoutResponse from(LogoutResult result) {
        return new LogoutResponse(
                result.logoutAccepted(),
                result.refreshTokenRevoked(),
                result.logoutScope()
        );
    }
}
