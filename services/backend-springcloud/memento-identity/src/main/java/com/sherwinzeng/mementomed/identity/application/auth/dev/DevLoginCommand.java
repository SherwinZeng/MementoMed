package com.sherwinzeng.mementomed.identity.application.auth.dev;

import com.sherwinzeng.mementomed.identity.domain.auth.IdentityClientType;

/**
 * Command object for local development login.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param clientType client surface that requested login
 * @param deviceId optional client device identifier
 * @param deviceName optional human-readable client device name
 */
public record DevLoginCommand(
        IdentityClientType clientType,
        String deviceId,
        String deviceName
) {
    /**
     * Creates a normalized development login command.
     *
     * @param clientType client surface that requested login
     * @param deviceId optional client device identifier
     * @param deviceName optional human-readable client device name
     */
    public DevLoginCommand {
        if (clientType == null) {
            clientType = IdentityClientType.APP;
        }
        deviceId = deviceId == null ? null : deviceId.trim();
        deviceName = deviceName == null ? null : deviceName.trim();
    }
}
