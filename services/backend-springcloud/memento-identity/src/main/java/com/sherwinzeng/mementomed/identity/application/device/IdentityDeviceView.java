package com.sherwinzeng.mementomed.identity.application.device;

import java.time.Instant;

import com.sherwinzeng.mementomed.identity.domain.device.IdentityDevice;

/**
 * Read model for one account login device.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param deviceId public account-scoped device identifier
 * @param deviceName human-readable device name
 * @param clientType client surface code
 * @param trusted whether current-phone verification trusted this device
 * @param current whether this is the calling device
 * @param firstSeenAt first successful authentication time
 * @param lastActiveAt latest successful login or token refresh time
 * @param trustedAt latest trust verification time
 */
public record IdentityDeviceView(
        String deviceId,
        String deviceName,
        String clientType,
        boolean trusted,
        boolean current,
        Instant firstSeenAt,
        Instant lastActiveAt,
        Instant trustedAt
) {
    /** Builds a device read model without exposing its installation fingerprint. */
    public static IdentityDeviceView from(IdentityDevice device, String currentDeviceId) {
        return new IdentityDeviceView(
                device.publicDeviceId(),
                device.deviceName(),
                device.clientType(),
                device.canManageDevices(),
                device.publicDeviceId().equals(currentDeviceId),
                device.firstSeenAt(),
                device.lastActiveAt(),
                device.trustedAt()
        );
    }
}
