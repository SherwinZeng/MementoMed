package com.sherwinzeng.mementomed.identity.application.device;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.sherwinzeng.mementomed.identity.application.auth.phone.PhoneNumberRevealer;
import com.sherwinzeng.mementomed.identity.application.auth.phone.PhoneSmsLoginProperties;
import com.sherwinzeng.mementomed.identity.application.auth.phone.PhoneVerificationCodeRepository;
import com.sherwinzeng.mementomed.identity.application.auth.phone.PhoneVerificationCodeSender;
import com.sherwinzeng.mementomed.identity.application.auth.session.ActiveAccessSessionRegistry;
import com.sherwinzeng.mementomed.identity.domain.auth.IdentityClientType;
import com.sherwinzeng.mementomed.identity.domain.auth.RefreshTokenRepository;
import com.sherwinzeng.mementomed.identity.domain.device.DeviceStatus;
import com.sherwinzeng.mementomed.identity.domain.device.IdentityDevice;
import com.sherwinzeng.mementomed.identity.domain.device.IdentityDeviceRepository;
import com.sherwinzeng.mementomed.identity.domain.phone.PhoneCredential;
import com.sherwinzeng.mementomed.identity.domain.phone.PhoneCredentialRepository;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityAccountStatus;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUser;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUserRepository;

/**
 * Unit tests for trusted-device access control and remote session revocation.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class IdentityDeviceManagementApplicationServiceTest {
    private static final Long USER_ID = 7L;
    private static final String PUBLIC_USER_ID = "usr_device_test";
    private static final String CURRENT_DEVICE_ID = "dev_current";
    private static final String TARGET_DEVICE_ID = "dev_target";

    /**
     * Ensures an untrusted current device cannot inspect the account's other login devices.
     */
    @Test
    void listDevicesShouldRequireTrustedCurrentDevice() {
        Fixture fixture = fixture();
        when(fixture.deviceRepository.findByPublicDeviceId(CURRENT_DEVICE_ID))
                .thenReturn(Optional.of(device(CURRENT_DEVICE_ID, false)));

        assertThatThrownBy(() -> fixture.service.listDevices(PUBLIC_USER_ID, CURRENT_DEVICE_ID))
                .isInstanceOfSatisfying(IdentityDeviceException.class,
                        exception -> assertThat(exception.code()).isEqualTo("DEVICE_TRUST_REQUIRED"));
    }

    /**
     * Ensures a valid current-phone verification code grants trust to the calling device.
     */
    @Test
    void trustCurrentDeviceShouldPersistTrustedState() {
        Fixture fixture = fixture();
        IdentityDevice currentDevice = device(CURRENT_DEVICE_ID, false);
        when(fixture.deviceRepository.findByPublicDeviceId(CURRENT_DEVICE_ID))
                .thenReturn(Optional.of(currentDevice));
        when(fixture.phoneCredentialRepository.findByUserId(USER_ID))
                .thenReturn(Optional.of(phoneCredential()));
        when(fixture.verificationCodeRepository.consumeSmsCode(any(), any())).thenReturn(true);
        when(fixture.deviceRepository.save(any(IdentityDevice.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        IdentityDeviceView trusted = fixture.service.trustCurrentDevice(
                PUBLIC_USER_ID,
                CURRENT_DEVICE_ID,
                "123456"
        );

        assertThat(trusted.trusted()).isTrue();
        assertThat(trusted.current()).isTrue();
        ArgumentCaptor<IdentityDevice> deviceCaptor = ArgumentCaptor.forClass(IdentityDevice.class);
        verify(fixture.deviceRepository).save(deviceCaptor.capture());
        assertThat(deviceCaptor.getValue().canManageDevices()).isTrue();
    }

    /**
     * Ensures a trusted current device revokes another device and every server-side session.
     */
    @Test
    void revokeDeviceShouldInvalidateTargetDeviceSessions() {
        Fixture fixture = fixture();
        when(fixture.deviceRepository.findByPublicDeviceId(CURRENT_DEVICE_ID))
                .thenReturn(Optional.of(device(CURRENT_DEVICE_ID, true)));
        when(fixture.deviceRepository.findByPublicDeviceId(TARGET_DEVICE_ID))
                .thenReturn(Optional.of(device(TARGET_DEVICE_ID, true)));
        when(fixture.deviceRepository.save(any(IdentityDevice.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(fixture.refreshTokenRepository.revokeActiveByUserIdAndDeviceId(
                USER_ID,
                TARGET_DEVICE_ID,
                "DEVICE_REMOTE_REVOKED"
        )).thenReturn(2);

        IdentityDeviceRevocationResult result = fixture.service.revokeDevice(
                PUBLIC_USER_ID,
                CURRENT_DEVICE_ID,
                TARGET_DEVICE_ID
        );

        assertThat(result.deviceId()).isEqualTo(TARGET_DEVICE_ID);
        assertThat(result.refreshSessionsRevoked()).isEqualTo(2);
        ArgumentCaptor<IdentityDevice> deviceCaptor = ArgumentCaptor.forClass(IdentityDevice.class);
        verify(fixture.deviceRepository).save(deviceCaptor.capture());
        assertThat(deviceCaptor.getValue().deviceStatus()).isEqualTo(DeviceStatus.REVOKED);
        verify(fixture.activeSessionRegistry).revokeDevice(TARGET_DEVICE_ID);
    }

    private Fixture fixture() {
        IdentityUserRepository userRepository = mock(IdentityUserRepository.class);
        IdentityDeviceRepository deviceRepository = mock(IdentityDeviceRepository.class);
        PhoneCredentialRepository phoneCredentialRepository = mock(PhoneCredentialRepository.class);
        PhoneVerificationCodeRepository verificationCodeRepository = mock(PhoneVerificationCodeRepository.class);
        RefreshTokenRepository refreshTokenRepository = mock(RefreshTokenRepository.class);
        ActiveAccessSessionRegistry activeSessionRegistry = mock(ActiveAccessSessionRegistry.class);
        when(userRepository.findByPublicUserId(PUBLIC_USER_ID)).thenReturn(Optional.of(enabledUser()));
        IdentityDeviceManagementApplicationService service = new IdentityDeviceManagementApplicationService(
                userRepository,
                deviceRepository,
                phoneCredentialRepository,
                mock(PhoneNumberRevealer.class),
                verificationCodeRepository,
                mock(PhoneVerificationCodeSender.class),
                new PhoneSmsLoginProperties(),
                refreshTokenRepository,
                activeSessionRegistry
        );
        return new Fixture(
                service,
                deviceRepository,
                phoneCredentialRepository,
                verificationCodeRepository,
                refreshTokenRepository,
                activeSessionRegistry
        );
    }

    private IdentityUser enabledUser() {
        return new IdentityUser(
                USER_ID,
                PUBLIC_USER_ID,
                "Memento Med Learner",
                null,
                IdentityAccountStatus.ENABLED,
                "PHONE",
                Instant.now()
        );
    }

    private IdentityDevice device(String publicDeviceId, boolean trusted) {
        IdentityDevice device = IdentityDevice.register(
                publicDeviceId,
                USER_ID,
                "hash-" + publicDeviceId,
                publicDeviceId.equals(CURRENT_DEVICE_ID) ? "Current iPhone" : "Other iPhone",
                IdentityClientType.APP.name(),
                Instant.now().minusSeconds(3600L)
        );
        return trusted ? device.trust(Instant.now().minusSeconds(1800L)) : device;
    }

    private PhoneCredential phoneCredential() {
        Instant boundAt = Instant.now().minusSeconds(7200L);
        return new PhoneCredential(
                9L,
                USER_ID,
                "phone-hash",
                "phone-ciphertext",
                true,
                boundAt,
                boundAt
        );
    }

    private record Fixture(
            IdentityDeviceManagementApplicationService service,
            IdentityDeviceRepository deviceRepository,
            PhoneCredentialRepository phoneCredentialRepository,
            PhoneVerificationCodeRepository verificationCodeRepository,
            RefreshTokenRepository refreshTokenRepository,
            ActiveAccessSessionRegistry activeSessionRegistry
    ) {
    }
}
