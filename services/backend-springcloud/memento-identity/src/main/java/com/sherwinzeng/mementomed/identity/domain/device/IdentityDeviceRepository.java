package com.sherwinzeng.mementomed.identity.domain.device;

import java.util.List;
import java.util.Optional;

/**
 * Repository port for account-scoped identity devices.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface IdentityDeviceRepository {
    IdentityDevice save(IdentityDevice device);

    Optional<IdentityDevice> findByUserIdAndInstallationIdHash(Long userId, String installationIdHash);

    Optional<IdentityDevice> findByPublicDeviceId(String publicDeviceId);

    List<IdentityDevice> findByUserId(Long userId);
}
