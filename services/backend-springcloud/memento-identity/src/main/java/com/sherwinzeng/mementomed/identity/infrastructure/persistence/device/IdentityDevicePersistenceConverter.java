package com.sherwinzeng.mementomed.identity.infrastructure.persistence.device;

import com.sherwinzeng.mementomed.identity.domain.device.DeviceStatus;
import com.sherwinzeng.mementomed.identity.domain.device.DeviceTrustStatus;
import com.sherwinzeng.mementomed.identity.domain.device.IdentityDevice;

/**
 * Converts identity devices between domain and persistence models.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
final class IdentityDevicePersistenceConverter {
    private IdentityDevicePersistenceConverter() {
    }

    static IdentityDevice toDomain(IdentityDeviceEntity entity) {
        return new IdentityDevice(
                entity.getId(),
                entity.getPublicDeviceId(),
                entity.getUserId(),
                entity.getInstallationIdHash(),
                entity.getDeviceName(),
                entity.getClientType(),
                DeviceTrustStatus.valueOf(entity.getTrustStatus()),
                DeviceStatus.valueOf(entity.getDeviceStatus()),
                entity.getFirstSeenAt(),
                entity.getLastActiveAt(),
                entity.getTrustedAt(),
                entity.getRevokedAt(),
                entity.getVersion()
        );
    }

    static IdentityDeviceEntity toEntity(IdentityDevice device) {
        IdentityDeviceEntity entity = new IdentityDeviceEntity();
        entity.setId(device.id());
        entity.setPublicDeviceId(device.publicDeviceId());
        entity.setUserId(device.userId());
        entity.setInstallationIdHash(device.installationIdHash());
        entity.setDeviceName(device.deviceName());
        entity.setClientType(device.clientType());
        entity.setTrustStatus(device.trustStatus().name());
        entity.setDeviceStatus(device.deviceStatus().name());
        entity.setFirstSeenAt(device.firstSeenAt());
        entity.setLastActiveAt(device.lastActiveAt());
        entity.setTrustedAt(device.trustedAt());
        entity.setRevokedAt(device.revokedAt());
        entity.setVersion(device.version());
        return entity;
    }
}
