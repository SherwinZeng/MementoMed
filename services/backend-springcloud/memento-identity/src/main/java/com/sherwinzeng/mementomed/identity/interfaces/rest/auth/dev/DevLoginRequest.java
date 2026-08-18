package com.sherwinzeng.mementomed.identity.interfaces.rest.auth.dev;

import io.swagger.v3.oas.annotations.media.Schema;

import com.sherwinzeng.mementomed.identity.application.auth.dev.DevLoginCommand;
import com.sherwinzeng.mementomed.identity.domain.auth.IdentityClientType;

/**
 * Request body for development-only login.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param clientType client surface that requested login
 * @param deviceId optional client device identifier
 * @param deviceName optional human-readable client device name
 */
@Schema(description = "Development login request")
public record DevLoginRequest(
        @Schema(description = "Public client type. Defaults to APP.", example = "APP", allowableValues = {"APP", "H5", "PC"})
        String clientType,

        @Schema(description = "Optional client device identifier", example = "ios-simulator-iphone-17-pro-max")
        String deviceId,

        @Schema(description = "Optional human-readable client device name", example = "iPhone 17 Pro Max")
        String deviceName
) {
    /**
     * Converts the REST request into an application command.
     *
     * @return development login command
     */
    public DevLoginCommand toCommand() {
        return new DevLoginCommand(
                IdentityClientType.fromPublicAuthentication(clientType),
                deviceId,
                deviceName
        );
    }
}
