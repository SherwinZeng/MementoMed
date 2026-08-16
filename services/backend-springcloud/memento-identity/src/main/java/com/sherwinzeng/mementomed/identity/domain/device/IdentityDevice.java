package com.sherwinzeng.mementomed.identity.domain.device;

import java.time.Instant;
import java.util.Objects;

/**
 * Account-scoped device aggregate used for trusted-device and session management.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param id persistence identifier
 * @param publicDeviceId non-sequential device identifier exposed to authenticated clients
 * @param userId owning identity user identifier
 * @param installationIdHash protected app-installation identifier
 * @param deviceName human-readable device name
 * @param clientType client surface such as APP or PC
 * @param trustStatus current trust decision
 * @param deviceStatus device lifecycle status
 * @param firstSeenAt first successful login time
 * @param lastActiveAt latest successful login or refresh time
 * @param trustedAt latest successful trust verification time
 * @param revokedAt device revocation time
 * @param version optimistic locking version
 */
public record IdentityDevice(
        Long id,
        String publicDeviceId,
        Long userId,
        String installationIdHash,
        String deviceName,
        String clientType,
        DeviceTrustStatus trustStatus,
        DeviceStatus deviceStatus,
        Instant firstSeenAt,
        Instant lastActiveAt,
        Instant trustedAt,
        Instant revokedAt,
        Integer version
) {
    /** Normalizes one account device aggregate. */
    public IdentityDevice {
        Objects.requireNonNull(publicDeviceId, "publicDeviceId must not be null");
        Objects.requireNonNull(userId, "userId must not be null");
        Objects.requireNonNull(installationIdHash, "installationIdHash must not be null");
        Objects.requireNonNull(deviceName, "deviceName must not be null");
        Objects.requireNonNull(clientType, "clientType must not be null");
        Objects.requireNonNull(trustStatus, "trustStatus must not be null");
        Objects.requireNonNull(deviceStatus, "deviceStatus must not be null");
        Objects.requireNonNull(firstSeenAt, "firstSeenAt must not be null");
        Objects.requireNonNull(lastActiveAt, "lastActiveAt must not be null");
        publicDeviceId = requireText(publicDeviceId, "publicDeviceId");
        installationIdHash = requireText(installationIdHash, "installationIdHash");
        deviceName = requireText(deviceName, "deviceName");
        clientType = requireText(clientType, "clientType");
        version = version == null ? 0 : version;
    }

    /** Creates a newly observed untrusted device. */
    public static IdentityDevice register(
            String publicDeviceId,
            Long userId,
            String installationIdHash,
            String deviceName,
            String clientType,
            Instant observedAt
    ) {
        return new IdentityDevice(
                null,
                publicDeviceId,
                userId,
                installationIdHash,
                deviceName,
                clientType,
                DeviceTrustStatus.UNTRUSTED,
                DeviceStatus.ACTIVE,
                observedAt,
                observedAt,
                null,
                null,
                0
        );
    }

    /** Reactivates and updates a known installation after successful authentication. */
    public IdentityDevice observe(String latestDeviceName, String latestClientType, Instant observedAt) {
        boolean reactivated = deviceStatus == DeviceStatus.REVOKED;
        return new IdentityDevice(
                id,
                publicDeviceId,
                userId,
                installationIdHash,
                latestDeviceName,
                latestClientType,
                reactivated ? DeviceTrustStatus.UNTRUSTED : trustStatus,
                DeviceStatus.ACTIVE,
                firstSeenAt,
                observedAt,
                reactivated ? null : trustedAt,
                null,
                version
        );
    }

    /** Updates the latest activity time without changing the trust decision. */
    public IdentityDevice touch(Instant activeAt) {
        if (deviceStatus != DeviceStatus.ACTIVE) {
            throw new IllegalStateException("A revoked device cannot become active without authentication.");
        }
        return new IdentityDevice(
                id, publicDeviceId, userId, installationIdHash, deviceName, clientType,
                trustStatus, deviceStatus, firstSeenAt, activeAt, trustedAt, null, version
        );
    }

    /** Grants trusted-device status after current-phone verification. */
    public IdentityDevice trust(Instant verifiedAt) {
        if (deviceStatus != DeviceStatus.ACTIVE) {
            throw new IllegalStateException("A revoked device cannot become trusted.");
        }
        return new IdentityDevice(
                id, publicDeviceId, userId, installationIdHash, deviceName, clientType,
                DeviceTrustStatus.TRUSTED, deviceStatus, firstSeenAt, verifiedAt, verifiedAt, null, version
        );
    }

    /** Revokes this device and removes its trust decision. */
    public IdentityDevice revoke(Instant revokedAt) {
        return new IdentityDevice(
                id, publicDeviceId, userId, installationIdHash, deviceName, clientType,
                DeviceTrustStatus.UNTRUSTED, DeviceStatus.REVOKED, firstSeenAt, revokedAt, trustedAt, revokedAt, version
        );
    }

    /** Returns whether this device may manage other login devices. */
    public boolean canManageDevices() {
        return deviceStatus == DeviceStatus.ACTIVE && trustStatus == DeviceTrustStatus.TRUSTED;
    }

    private static String requireText(String value, String name) {
        String normalized = value.trim();
        if (normalized.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return normalized;
    }
}
