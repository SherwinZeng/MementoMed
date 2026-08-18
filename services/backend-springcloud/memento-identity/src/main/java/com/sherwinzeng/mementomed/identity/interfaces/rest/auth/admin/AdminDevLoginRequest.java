package com.sherwinzeng.mementomed.identity.interfaces.rest.auth.admin;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

import com.sherwinzeng.mementomed.identity.application.auth.dev.DevLoginCommand;
import com.sherwinzeng.mementomed.identity.domain.auth.IdentityClientType;

/**
 * Sanitized administration login request forwarded by the trusted gateway.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param deviceId optional administration workstation identifier
 * @param deviceName optional human-readable administration workstation name
 */
@Schema(description = "Gateway-authorized development administration login request")
public record AdminDevLoginRequest(
        @Size(max = 128)
        @Schema(description = "Administration workstation identifier")
        String deviceId,

        @Size(max = 128)
        @Schema(description = "Administration workstation name")
        String deviceName
) {
    /**
     * Creates a development login command whose client surface cannot be selected by the caller.
     *
     * @return fixed administration login command
     */
    public DevLoginCommand toCommand() {
        return new DevLoginCommand(IdentityClientType.ADMIN, deviceId, deviceName);
    }
}
