package com.sherwinzeng.mementomed.identity.application.auth;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.sherwinzeng.mementomed.identity.application.auth.session.ActiveAccessSessionRegistry;
import com.sherwinzeng.mementomed.identity.application.auth.session.AuthenticatedSessionApplicationService;
import com.sherwinzeng.mementomed.identity.application.device.IdentityDeviceRegistrationService;
import com.sherwinzeng.mementomed.identity.domain.auth.RefreshTokenRepository;
import com.sherwinzeng.mementomed.identity.domain.device.IdentityDevice;
import com.sherwinzeng.mementomed.identity.domain.device.IdentityDeviceRepository;

/**
 * Builds a deterministic device-aware authenticated session service for application tests.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public final class TestAuthenticatedSessionFactory {
    private TestAuthenticatedSessionFactory() {
    }

    /**
     * Creates the real session orchestration with in-memory device and access-session adapters.
     *
     * @param tokenIssuer deterministic token issuer
     * @param refreshTokenRepository test refresh-token repository
     * @return device-aware authenticated session application service
     */
    public static AuthenticatedSessionApplicationService create(
            LoginTokenIssuer tokenIssuer,
            RefreshTokenRepository refreshTokenRepository
    ) {
        IdentityDeviceRepository deviceRepository = new InMemoryIdentityDeviceRepository();
        IdentityDeviceRegistrationService registrationService = new IdentityDeviceRegistrationService(
                deviceRepository,
                installationId -> "test-hash-" + installationId
        );
        return new AuthenticatedSessionApplicationService(
                registrationService,
                tokenIssuer,
                refreshTokenRepository,
                new NoOpActiveAccessSessionRegistry()
        );
    }

    private static final class InMemoryIdentityDeviceRepository implements IdentityDeviceRepository {
        private final List<IdentityDevice> devices = new ArrayList<>();

        @Override
        public IdentityDevice save(IdentityDevice device) {
            devices.removeIf(existing -> existing.publicDeviceId().equals(device.publicDeviceId()));
            devices.add(device);
            return device;
        }

        @Override
        public Optional<IdentityDevice> findByUserIdAndInstallationIdHash(Long userId, String installationIdHash) {
            return devices.stream()
                    .filter(device -> device.userId().equals(userId))
                    .filter(device -> device.installationIdHash().equals(installationIdHash))
                    .findFirst();
        }

        @Override
        public Optional<IdentityDevice> findByPublicDeviceId(String publicDeviceId) {
            return devices.stream()
                    .filter(device -> device.publicDeviceId().equals(publicDeviceId))
                    .findFirst();
        }

        @Override
        public List<IdentityDevice> findByUserId(Long userId) {
            return devices.stream()
                    .filter(device -> device.userId().equals(userId))
                    .toList();
        }
    }

    private static final class NoOpActiveAccessSessionRegistry implements ActiveAccessSessionRegistry {
        @Override
        public void activate(
                String sessionId,
                String deviceId,
                Duration accessTokenTtl,
                Duration deviceIndexTtl
        ) {
            // The session projection is verified independently by gateway tests.
        }

        @Override
        public void revokeSession(String sessionId) {
            // No-op test adapter.
        }

        @Override
        public void revokeDevice(String deviceId) {
            // No-op test adapter.
        }
    }
}
