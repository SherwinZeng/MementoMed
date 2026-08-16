package com.sherwinzeng.mementomed.identity.application.device;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.sherwinzeng.mementomed.identity.application.auth.phone.PhoneNumberRevealer;
import com.sherwinzeng.mementomed.identity.application.auth.phone.PhoneSmsLoginProperties;
import com.sherwinzeng.mementomed.identity.application.auth.phone.PhoneVerificationCodeRepository;
import com.sherwinzeng.mementomed.identity.application.auth.phone.PhoneVerificationCodeSender;
import com.sherwinzeng.mementomed.identity.application.auth.phone.PhoneVerificationContext;
import com.sherwinzeng.mementomed.identity.application.auth.phone.PhoneVerificationPurpose;
import com.sherwinzeng.mementomed.identity.application.auth.session.ActiveAccessSessionRegistry;
import com.sherwinzeng.mementomed.identity.domain.auth.RefreshTokenRepository;
import com.sherwinzeng.mementomed.identity.domain.device.DeviceStatus;
import com.sherwinzeng.mementomed.identity.domain.device.IdentityDevice;
import com.sherwinzeng.mementomed.identity.domain.device.IdentityDeviceRepository;
import com.sherwinzeng.mementomed.identity.domain.phone.PhoneCredential;
import com.sherwinzeng.mementomed.identity.domain.phone.PhoneCredentialRepository;
import com.sherwinzeng.mementomed.identity.domain.phone.PhoneNumber;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUser;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUserRepository;

/**
 * Coordinates trusted-device verification, listing, and remote session revocation.
 *
 * <p>Only a trusted current device may read or revoke other login devices. An untrusted current
 * device can become trusted only after ownership verification through the account's bound phone.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Service
public class IdentityDeviceManagementApplicationService {
    private static final int SMS_CODE_BOUND = 1_000_000;
    private static final int SMS_CODE_LENGTH = 6;
    private static final String REMOTE_REVOKE_REASON = "DEVICE_REMOTE_REVOKED";

    private final IdentityUserRepository identityUserRepository;
    private final IdentityDeviceRepository identityDeviceRepository;
    private final PhoneCredentialRepository phoneCredentialRepository;
    private final PhoneNumberRevealer phoneNumberRevealer;
    private final PhoneVerificationCodeRepository verificationCodeRepository;
    private final PhoneVerificationCodeSender verificationCodeSender;
    private final PhoneSmsLoginProperties phoneProperties;
    private final RefreshTokenRepository refreshTokenRepository;
    private final ActiveAccessSessionRegistry activeSessionRegistry;
    private final SecureRandom secureRandom = new SecureRandom();

    @Autowired
    public IdentityDeviceManagementApplicationService(
            IdentityUserRepository identityUserRepository,
            IdentityDeviceRepository identityDeviceRepository,
            PhoneCredentialRepository phoneCredentialRepository,
            PhoneNumberRevealer phoneNumberRevealer,
            PhoneVerificationCodeRepository verificationCodeRepository,
            PhoneVerificationCodeSender verificationCodeSender,
            PhoneSmsLoginProperties phoneProperties,
            RefreshTokenRepository refreshTokenRepository,
            ActiveAccessSessionRegistry activeSessionRegistry
    ) {
        this.identityUserRepository = Objects.requireNonNull(identityUserRepository, "identityUserRepository must not be null");
        this.identityDeviceRepository = Objects.requireNonNull(identityDeviceRepository, "identityDeviceRepository must not be null");
        this.phoneCredentialRepository = Objects.requireNonNull(phoneCredentialRepository, "phoneCredentialRepository must not be null");
        this.phoneNumberRevealer = Objects.requireNonNull(phoneNumberRevealer, "phoneNumberRevealer must not be null");
        this.verificationCodeRepository = Objects.requireNonNull(verificationCodeRepository, "verificationCodeRepository must not be null");
        this.verificationCodeSender = Objects.requireNonNull(verificationCodeSender, "verificationCodeSender must not be null");
        this.phoneProperties = Objects.requireNonNull(phoneProperties, "phoneProperties must not be null");
        this.refreshTokenRepository = Objects.requireNonNull(refreshTokenRepository, "refreshTokenRepository must not be null");
        this.activeSessionRegistry = Objects.requireNonNull(activeSessionRegistry, "activeSessionRegistry must not be null");
    }

    /** Returns active account devices when the caller is the trusted current device. */
    public List<IdentityDeviceView> listDevices(String publicUserId, String currentDeviceId) {
        IdentityUser user = requireEnabledUser(publicUserId);
        requireTrustedCurrentDevice(user.id(), currentDeviceId);
        return identityDeviceRepository.findByUserId(user.id()).stream()
                .filter(device -> device.deviceStatus() == DeviceStatus.ACTIVE)
                .map(device -> IdentityDeviceView.from(device, currentDeviceId))
                .toList();
    }

    /** Sends current-phone verification before trusting the calling device. */
    public DeviceTrustSmsCodeResult sendTrustVerificationCode(
            String publicUserId,
            String currentDeviceId,
            boolean slideVerified
    ) {
        IdentityUser user = requireEnabledUser(publicUserId);
        IdentityDevice currentDevice = requireCurrentDevice(user.id(), currentDeviceId);
        if (currentDevice.canManageDevices()) {
            throw deviceException("DEVICE_ALREADY_TRUSTED", "identity.device.already-trusted");
        }
        if (!slideVerified) {
            throw deviceException("DEVICE_SLIDE_VERIFICATION_REQUIRED", "identity.device.slide-verification.required");
        }
        PhoneCredential phoneCredential = requireVerifiedPhone(user.id());
        PhoneNumber phoneNumber = revealPhoneNumber(phoneCredential);
        if (verificationCodeRepository.isSmsSendLocked(phoneCredential.phoneNumberHash())) {
            throw deviceException("DEVICE_SMS_SEND_TOO_FREQUENT", "identity.device.sms.too-frequent");
        }

        String code = randomSmsCode();
        verificationCodeSender.send(
                phoneNumber,
                code,
                phoneCredential.phoneNumberHash(),
                PhoneVerificationPurpose.VERIFY_BOUND_PHONE
        );
        Duration codeTtl = Duration.ofMinutes(phoneProperties.getCodeValidMinutes());
        Duration lockTtl = Duration.ofSeconds(phoneProperties.getSendIntervalSeconds());
        verificationCodeRepository.saveSmsCode(
                PhoneVerificationContext.deviceTrust(
                        phoneCredential.phoneNumberHash(),
                        currentDevice.publicDeviceId()
                ),
                code,
                codeTtl
        );
        verificationCodeRepository.lockSmsSend(phoneCredential.phoneNumberHash(), lockTtl);
        return new DeviceTrustSmsCodeResult(
                true,
                codeTtl.toSeconds(),
                lockTtl.toSeconds(),
                phoneNumber.maskedNationalNumber(),
                phoneProperties.isDebugCodeInResponse() ? code : null
        );
    }

    /** Trusts the calling device after consuming a valid current-phone SMS code. */
    @Transactional
    public IdentityDeviceView trustCurrentDevice(
            String publicUserId,
            String currentDeviceId,
            String verificationCode
    ) {
        IdentityUser user = requireEnabledUser(publicUserId);
        IdentityDevice currentDevice = requireCurrentDevice(user.id(), currentDeviceId);
        if (!StringUtils.hasText(verificationCode)) {
            throw deviceException("DEVICE_SMS_CODE_REQUIRED", "identity.device.sms-code.required");
        }
        PhoneCredential phoneCredential = requireVerifiedPhone(user.id());
        String context = PhoneVerificationContext.deviceTrust(
                phoneCredential.phoneNumberHash(),
                currentDevice.publicDeviceId()
        );
        if (!verificationCodeRepository.consumeSmsCode(context, verificationCode.trim())) {
            throw deviceException("DEVICE_SMS_CODE_INVALID", "identity.device.sms-code.invalid");
        }
        IdentityDevice trustedDevice = identityDeviceRepository.save(currentDevice.trust(Instant.now()));
        return IdentityDeviceView.from(trustedDevice, currentDeviceId);
    }

    /** Revokes another device and invalidates its access and refresh sessions immediately. */
    @Transactional
    public IdentityDeviceRevocationResult revokeDevice(
            String publicUserId,
            String currentDeviceId,
            String targetDeviceId
    ) {
        IdentityUser user = requireEnabledUser(publicUserId);
        requireTrustedCurrentDevice(user.id(), currentDeviceId);
        if (!StringUtils.hasText(targetDeviceId)) {
            throw deviceException("DEVICE_ID_REQUIRED", "identity.device.id.required");
        }
        if (targetDeviceId.trim().equals(currentDeviceId)) {
            throw deviceException("CURRENT_DEVICE_REVOKE_FORBIDDEN", "identity.device.current.revoke-forbidden");
        }
        IdentityDevice targetDevice = requireCurrentDevice(user.id(), targetDeviceId.trim());
        identityDeviceRepository.save(targetDevice.revoke(Instant.now()));
        int revokedSessions = refreshTokenRepository.revokeActiveByUserIdAndDeviceId(
                user.id(),
                targetDevice.publicDeviceId(),
                REMOTE_REVOKE_REASON
        );
        activeSessionRegistry.revokeDevice(targetDevice.publicDeviceId());
        return new IdentityDeviceRevocationResult(targetDevice.publicDeviceId(), revokedSessions);
    }

    private IdentityUser requireEnabledUser(String publicUserId) {
        if (!StringUtils.hasText(publicUserId)) {
            throw deviceException("IDENTITY_ACCOUNT_PROFILE_NOT_FOUND", "identity.device.account.not-found");
        }
        IdentityUser user = identityUserRepository.findByPublicUserId(publicUserId.trim())
                .orElseThrow(() -> deviceException(
                        "IDENTITY_ACCOUNT_PROFILE_NOT_FOUND",
                        "identity.device.account.not-found"
                ));
        if (!user.accountStatus().canIssueLoginTokens()) {
            throw deviceException("IDENTITY_ACCOUNT_DISABLED", "identity.device.account.disabled");
        }
        return user;
    }

    private IdentityDevice requireTrustedCurrentDevice(Long userId, String currentDeviceId) {
        IdentityDevice device = requireCurrentDevice(userId, currentDeviceId);
        if (!device.canManageDevices()) {
            throw deviceException("DEVICE_TRUST_REQUIRED", "identity.device.trust.required");
        }
        return device;
    }

    private IdentityDevice requireCurrentDevice(Long userId, String deviceId) {
        if (!StringUtils.hasText(deviceId)) {
            throw deviceException("DEVICE_ID_REQUIRED", "identity.device.id.required");
        }
        IdentityDevice device = identityDeviceRepository.findByPublicDeviceId(deviceId.trim())
                .orElseThrow(() -> deviceException("DEVICE_NOT_FOUND", "identity.device.not-found"));
        if (!device.userId().equals(userId) || device.deviceStatus() != DeviceStatus.ACTIVE) {
            throw deviceException("DEVICE_NOT_FOUND", "identity.device.not-found");
        }
        return device;
    }

    private PhoneCredential requireVerifiedPhone(Long userId) {
        PhoneCredential credential = phoneCredentialRepository.findByUserId(userId)
                .orElseThrow(() -> deviceException("ACCOUNT_PHONE_NOT_BOUND", "identity.device.phone.not-bound"));
        if (!credential.verified()) {
            throw deviceException("ACCOUNT_PHONE_NOT_VERIFIED", "identity.device.phone.not-verified");
        }
        return credential;
    }

    private PhoneNumber revealPhoneNumber(PhoneCredential credential) {
        try {
            return phoneNumberRevealer.reveal(credential.phoneNumberEncrypted());
        } catch (IllegalArgumentException exception) {
            throw deviceException("IDENTITY_PHONE_RECOVERY_FAILED", "identity.device.phone.recovery-failed");
        }
    }

    private String randomSmsCode() {
        return String.format("%0" + SMS_CODE_LENGTH + "d", secureRandom.nextInt(SMS_CODE_BOUND));
    }

    private IdentityDeviceException deviceException(String code, String messageKey) {
        return new IdentityDeviceException(code, messageKey);
    }
}
