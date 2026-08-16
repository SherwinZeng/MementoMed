package com.sherwinzeng.mementomed.identity.interfaces.rest.account.device;

import java.time.Instant;

import io.swagger.v3.oas.annotations.media.Schema;

import com.sherwinzeng.mementomed.identity.application.device.IdentityDeviceView;

/**
 * Privacy-safe response for one account login device.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Schema(description = "Account login device")
public record IdentityDeviceResponse(
        String deviceId,
        String deviceName,
        String clientType,
        boolean trusted,
        boolean current,
        Instant firstSeenAt,
        Instant lastActiveAt,
        Instant trustedAt
) {
    /** Converts the application read model to a REST response. */
    public static IdentityDeviceResponse from(IdentityDeviceView device) {
        return new IdentityDeviceResponse(
                device.deviceId(),
                device.deviceName(),
                device.clientType(),
                device.trusted(),
                device.current(),
                device.firstSeenAt(),
                device.lastActiveAt(),
                device.trustedAt()
        );
    }
}
