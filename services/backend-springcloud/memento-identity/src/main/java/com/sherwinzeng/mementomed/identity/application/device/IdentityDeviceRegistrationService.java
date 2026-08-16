package com.sherwinzeng.mementomed.identity.application.device;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.sherwinzeng.mementomed.identity.domain.auth.IdentityClientType;
import com.sherwinzeng.mementomed.identity.domain.device.IdentityDevice;
import com.sherwinzeng.mementomed.identity.domain.device.IdentityDeviceRepository;

/**
 * Registers authenticated app installations as account-scoped identity devices.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Service
public class IdentityDeviceRegistrationService {
    private static final String PUBLIC_DEVICE_PREFIX = "dev_";

    private final IdentityDeviceRepository deviceRepository;
    private final DeviceInstallationIdProtector installationIdProtector;

    @Autowired
    public IdentityDeviceRegistrationService(
            IdentityDeviceRepository deviceRepository,
            DeviceInstallationIdProtector installationIdProtector
    ) {
        this.deviceRepository = Objects.requireNonNull(deviceRepository, "deviceRepository must not be null");
        this.installationIdProtector = Objects.requireNonNull(
                installationIdProtector,
                "installationIdProtector must not be null"
        );
    }

    /** Registers or reactivates the installation that completed authentication. */
    @Transactional
    public IdentityDevice register(
            Long userId,
            String installationId,
            String deviceName,
            IdentityClientType clientType,
            Instant observedAt
    ) {
        Objects.requireNonNull(userId, "userId must not be null");
        Objects.requireNonNull(clientType, "clientType must not be null");
        Objects.requireNonNull(observedAt, "observedAt must not be null");
        if (!StringUtils.hasText(installationId)) {
            throw new IdentityDeviceException(
                    "DEVICE_INSTALLATION_ID_REQUIRED",
                    "identity.device.installation-id.required"
            );
        }
        String installationIdHash = installationIdProtector.protect(installationId.trim());
        String normalizedName = StringUtils.hasText(deviceName)
                ? deviceName.trim()
                : clientType.name() + " device";
        IdentityDevice existing = deviceRepository
                .findByUserIdAndInstallationIdHash(userId, installationIdHash)
                .orElse(null);
        if (existing != null) {
            return deviceRepository.save(existing.observe(normalizedName, clientType.name(), observedAt));
        }
        return deviceRepository.save(IdentityDevice.register(
                PUBLIC_DEVICE_PREFIX + UUID.randomUUID().toString().replace("-", ""),
                userId,
                installationIdHash,
                normalizedName,
                clientType.name(),
                observedAt
        ));
    }
}
