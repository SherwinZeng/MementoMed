package com.sherwinzeng.mementomed.identity.interfaces.rest.auth.session;

import io.swagger.v3.oas.annotations.media.Schema;

import com.sherwinzeng.mementomed.identity.application.auth.session.LogoutCommand;
import com.sherwinzeng.mementomed.identity.application.auth.session.LogoutScope;

/**
 * Request body for current-device logout.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param refreshToken raw Memento Med refresh token from the current mobile session
 * @param logoutScope logout scope requested by the client
 */
@Schema(description = "Memento Med logout request")
public record LogoutRequest(
        @Schema(description = "Raw refresh token returned by login")
        String refreshToken,

        @Schema(description = "Logout scope", example = "CURRENT_DEVICE")
        LogoutScope logoutScope
) {
    /**
     * Converts the REST request into an application command.
     *
     * @return logout command
     */
    public LogoutCommand toCommand() {
        return new LogoutCommand(
                refreshToken,
                logoutScope == null ? LogoutScope.CURRENT_DEVICE : logoutScope
        );
    }
}
