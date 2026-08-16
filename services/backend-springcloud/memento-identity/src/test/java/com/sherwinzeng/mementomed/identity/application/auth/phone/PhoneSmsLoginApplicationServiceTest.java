package com.sherwinzeng.mementomed.identity.application.auth.phone;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.sherwinzeng.mementomed.identity.application.auth.FixedLoginTokenIssuer;
import com.sherwinzeng.mementomed.identity.application.auth.LoginTokenIssuer;
import com.sherwinzeng.mementomed.identity.application.auth.binding.IssuedSocialBindingTicket;
import com.sherwinzeng.mementomed.identity.application.auth.binding.SocialBindingChallenge;
import com.sherwinzeng.mementomed.identity.application.auth.binding.SocialBindingTicketStore;
import com.sherwinzeng.mementomed.identity.application.auth.SocialLoginException;
import com.sherwinzeng.mementomed.identity.application.auth.TestAuthenticatedSessionFactory;
import com.sherwinzeng.mementomed.identity.domain.auth.IdentityClientType;
import com.sherwinzeng.mementomed.identity.domain.auth.IssuedLoginTokens;
import com.sherwinzeng.mementomed.identity.domain.auth.ProtectedSocialIdentity;
import com.sherwinzeng.mementomed.identity.domain.auth.RefreshTokenRepository;
import com.sherwinzeng.mementomed.identity.domain.auth.RefreshTokenSession;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginProvider;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginStatus;
import com.sherwinzeng.mementomed.identity.domain.phone.PhoneCredential;
import com.sherwinzeng.mementomed.identity.domain.phone.PhoneCredentialRepository;
import com.sherwinzeng.mementomed.identity.domain.phone.PhoneNumber;
import com.sherwinzeng.mementomed.identity.domain.phone.ProtectedPhoneNumber;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUser;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUserRepository;

/**
 * Unit tests for phone SMS verification login orchestration.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class PhoneSmsLoginApplicationServiceTest {
    /**
     * Ensures SMS sending is rejected until the mobile slide verification succeeds.
     */
    @Test
    void sendSmsCodeShouldRejectWhenSlideVerificationNotPassed() {
        PhoneSmsLoginApplicationService service = createFixture().service;

        assertThatThrownBy(() -> service.sendSmsCode(new PhoneSmsCodeCommand("13800138000", false)))
                .isInstanceOf(SocialLoginException.class)
                .hasMessageContaining("slide verification");
    }

    /**
     * Ensures a verified phone can receive an SMS code and local rate-limit state is stored.
     */
    @Test
    void sendSmsCodeShouldSendAndPersistVerificationCode() {
        Fixture fixture = createFixture();

        PhoneSmsCodeResult result = fixture.service.sendSmsCode(new PhoneSmsCodeCommand("13800138000", true));

        assertThat(result.sent()).isTrue();
        assertThat(result.debugCode()).hasSize(6);
        assertThat(fixture.sender.sentCodes).containsExactly(result.debugCode());
        assertThat(fixture.codeRepository.smsCodes).containsEntry("hash-13800138000", result.debugCode());
        assertThat(fixture.codeRepository.lockedPhoneHashes).contains("hash-13800138000");
    }

    /**
     * Ensures first social login selects the dedicated phone binding template purpose.
     */
    @Test
    void sendSmsCodeShouldUseBindingPurposeForSocialOnboarding() {
        Fixture fixture = createFixture();

        fixture.service.sendSmsCode(new PhoneSmsCodeCommand(
                "13800138000",
                true,
                PhoneVerificationPurpose.BIND_PHONE,
                "binding-ticket"
        ));

        assertThat(fixture.sender.sentPurposes).containsExactly(PhoneVerificationPurpose.BIND_PHONE);
    }

    /**
     * Ensures a valid SMS code creates a local user, binds the phone credential, and issues tokens.
     */
    @Test
    void loginShouldCreateUserBindPhoneCredentialAndIssueTokens() {
        Fixture fixture = createFixture();
        fixture.codeRepository.saveSmsCode("hash-13800138000", "123456", Duration.ofMinutes(5));

        PhoneSmsLoginResult result = fixture.service.login(new PhoneSmsLoginCommand(
                "13800138000",
                "123456",
                IdentityClientType.APP,
                "iphone-17-pro-max",
                "iPhone 17 Pro Max"
        ));

        assertThat(result.status()).isEqualTo(SocialLoginStatus.APPLICATION_TOKEN_ISSUED);
        assertThat(result.applicationTokenIssued()).isTrue();
        assertThat(result.newUser()).isTrue();
        assertThat(result.principal().provider()).isEqualTo(SocialLoginProvider.PHONE);
        assertThat(result.user().publicUserId()).isEqualTo("usr_phone_001");
        assertThat(fixture.identityUserRepository.users).hasSize(1);
        assertThat(fixture.phoneCredentialRepository.phoneCredentials).hasSize(1);
        assertThat(fixture.phoneCredentialRepository.phoneCredentials.get(0).phoneNumberHash())
                .isEqualTo("hash-13800138000");
        assertThat(fixture.refreshTokenRepository.refreshTokenSessions).hasSize(1);
        assertThat(fixture.refreshTokenRepository.refreshTokenSessions.get(0).deviceName())
                .isEqualTo("iPhone 17 Pro Max");
    }

    private Fixture createFixture() {
        InMemoryIdentityUserRepository identityUserRepository = new InMemoryIdentityUserRepository();
        InMemoryPhoneCredentialRepository phoneCredentialRepository = new InMemoryPhoneCredentialRepository();
        InMemoryRefreshTokenRepository refreshTokenRepository = new InMemoryRefreshTokenRepository();
        InMemoryPhoneVerificationCodeRepository codeRepository = new InMemoryPhoneVerificationCodeRepository();
        CapturingPhoneVerificationCodeSender sender = new CapturingPhoneVerificationCodeSender();
        LoginTokenIssuer loginTokenIssuer = new FixedLoginTokenIssuer();
        PhoneSmsLoginProperties properties = new PhoneSmsLoginProperties();
        properties.setDebugCodeInResponse(true);
        properties.setDisplayName("Memento Med Phone Learner");
        PhoneSmsLoginApplicationService service = new PhoneSmsLoginApplicationService(
                identityUserRepository,
                phoneCredentialRepository,
                TestAuthenticatedSessionFactory.create(loginTokenIssuer, refreshTokenRepository),
                phoneNumber -> new ProtectedPhoneNumber("hash-" + phoneNumber.nationalNumber(), "encrypted-phone"),
                codeRepository,
                sender,
                () -> "usr_phone_001",
                properties,
                new StubSocialBindingTicketStore()
        );
        return new Fixture(
                service,
                identityUserRepository,
                phoneCredentialRepository,
                refreshTokenRepository,
                codeRepository,
                sender
        );
    }

    private record Fixture(
            PhoneSmsLoginApplicationService service,
            InMemoryIdentityUserRepository identityUserRepository,
            InMemoryPhoneCredentialRepository phoneCredentialRepository,
            InMemoryRefreshTokenRepository refreshTokenRepository,
            InMemoryPhoneVerificationCodeRepository codeRepository,
            CapturingPhoneVerificationCodeSender sender
    ) {
    }

    private static final class InMemoryIdentityUserRepository implements IdentityUserRepository {
        private final List<IdentityUser> users = new ArrayList<>();

        @Override
        public Optional<IdentityUser> findById(Long userId) {
            return users.stream()
                    .filter(user -> user.id().equals(userId))
                    .findFirst();
        }

        @Override
        public Optional<IdentityUser> findByPublicUserId(String publicUserId) {
            return users.stream()
                    .filter(user -> user.publicUserId().equals(publicUserId))
                    .findFirst();
        }

        @Override
        public IdentityUser save(IdentityUser user) {
            IdentityUser savedUser = user.id() == null
                    ? new IdentityUser(
                            (long) users.size() + 1L,
                            user.publicUserId(),
                            user.displayName(),
                            user.avatarUrl(),
                            user.accountStatus(),
                            user.registrationProvider(),
                            user.lastLoginAt()
                    )
                    : user;
            users.removeIf(existingUser -> existingUser.id().equals(savedUser.id()));
            users.add(savedUser);
            return savedUser;
        }
    }

    private static final class InMemoryPhoneCredentialRepository implements PhoneCredentialRepository {
        private final List<PhoneCredential> phoneCredentials = new ArrayList<>();

        @Override
        public Optional<PhoneCredential> findByPhoneNumberHash(String phoneNumberHash) {
            return phoneCredentials.stream()
                    .filter(phoneCredential -> phoneCredential.phoneNumberHash().equals(phoneNumberHash))
                    .findFirst();
        }

        @Override
        public Optional<PhoneCredential> findByUserId(Long userId) {
            return phoneCredentials.stream()
                    .filter(phoneCredential -> phoneCredential.userId().equals(userId))
                    .filter(PhoneCredential::verified)
                    .findFirst();
        }

        @Override
        public boolean existsByUserId(Long userId) {
            return phoneCredentials.stream()
                    .anyMatch(phoneCredential -> phoneCredential.userId().equals(userId) && phoneCredential.verified());
        }

        @Override
        public PhoneCredential save(PhoneCredential phoneCredential) {
            PhoneCredential savedPhoneCredential = phoneCredential.id() == null
                    ? new PhoneCredential(
                            (long) phoneCredentials.size() + 1L,
                            phoneCredential.userId(),
                            phoneCredential.phoneNumberHash(),
                            phoneCredential.phoneNumberEncrypted(),
                            phoneCredential.verified(),
                            phoneCredential.boundAt(),
                            phoneCredential.lastLoginAt()
                    )
                    : phoneCredential;
            phoneCredentials.removeIf(existingPhoneCredential -> existingPhoneCredential.id().equals(savedPhoneCredential.id()));
            phoneCredentials.add(savedPhoneCredential);
            return savedPhoneCredential;
        }
    }

    private static final class InMemoryRefreshTokenRepository implements RefreshTokenRepository {
        private final List<RefreshTokenSession> refreshTokenSessions = new ArrayList<>();

        @Override
        public RefreshTokenSession save(RefreshTokenSession refreshTokenSession) {
            RefreshTokenSession savedRefreshTokenSession = new RefreshTokenSession(
                    (long) refreshTokenSessions.size() + 1L,
                    refreshTokenSession.userId(),
                    refreshTokenSession.tokenId(),
                    refreshTokenSession.tokenFamilyId(),
                    refreshTokenSession.tokenHash(),
                    refreshTokenSession.loginProvider(),
                    refreshTokenSession.sandbox(),
                    refreshTokenSession.clientType(),
                    refreshTokenSession.deviceId(),
                    refreshTokenSession.deviceName(),
                    refreshTokenSession.issuedAt() == null ? Instant.now() : refreshTokenSession.issuedAt(),
                    refreshTokenSession.expiresAt(),
                    refreshTokenSession.lastUsedAt(),
                    refreshTokenSession.revokedAt(),
                    refreshTokenSession.revokeReason(),
                    refreshTokenSession.replacedByTokenId()
            );
            refreshTokenSessions.add(savedRefreshTokenSession);
            return savedRefreshTokenSession;
        }

        @Override
        public Optional<RefreshTokenSession> findByTokenHash(String tokenHash) {
            return refreshTokenSessions.stream()
                    .filter(session -> session.tokenHash().equals(tokenHash))
                    .findFirst();
        }

        @Override
        public boolean rotateActiveToken(String tokenHash, String replacementTokenId, Instant usedAt) {
            return false;
        }

        @Override
        public int revokeActiveTokenFamily(String tokenFamilyId, String revokeReason) {
            return 0;
        }

        @Override
        public boolean revokeByTokenHash(String tokenHash, String revokeReason) {
            return false;
        }

        @Override
        public int revokeActiveByUserIdAndDeviceId(Long userId, String deviceId, String revokeReason) {
            return 0;
        }
    }

    private static final class InMemoryPhoneVerificationCodeRepository implements PhoneVerificationCodeRepository {
        private final Map<String, String> smsCodes = new HashMap<>();
        private final List<String> lockedPhoneHashes = new ArrayList<>();

        @Override
        public boolean isSmsSendLocked(String phoneNumberHash) {
            return lockedPhoneHashes.contains(phoneNumberHash);
        }

        @Override
        public void lockSmsSend(String phoneNumberHash, Duration ttl) {
            lockedPhoneHashes.add(phoneNumberHash);
        }

        @Override
        public void saveSmsCode(String phoneNumberHash, String verificationCode, Duration ttl) {
            smsCodes.put(phoneNumberHash, verificationCode);
        }

        @Override
        public boolean consumeSmsCode(String phoneNumberHash, String verificationCode) {
            boolean matched = verificationCode.equals(smsCodes.get(phoneNumberHash));
            if (matched) {
                smsCodes.remove(phoneNumberHash);
            }
            return matched;
        }
    }

    private static final class CapturingPhoneVerificationCodeSender implements PhoneVerificationCodeSender {
        private final List<String> sentCodes = new ArrayList<>();
        private final List<PhoneVerificationPurpose> sentPurposes = new ArrayList<>();

        @Override
        public void send(
                PhoneNumber phoneNumber,
                String verificationCode,
                String phoneNumberHash,
                PhoneVerificationPurpose purpose
        ) {
            sentCodes.add(verificationCode);
            sentPurposes.add(purpose);
        }
    }

    private static final class StubSocialBindingTicketStore implements SocialBindingTicketStore {
        private final SocialBindingChallenge challenge = new SocialBindingChallenge(
                SocialLoginProvider.ALIPAY,
                new ProtectedSocialIdentity("provider-hash", "provider-encrypted"),
                true,
                null,
                null,
                IdentityClientType.APP,
                null,
                null,
                null
        );

        @Override
        public IssuedSocialBindingTicket issue(SocialBindingChallenge challenge, Duration ttl) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Optional<SocialBindingChallenge> find(String rawTicket) {
            return "binding-ticket".equals(rawTicket) ? Optional.of(challenge) : Optional.empty();
        }

        @Override
        public Optional<SocialBindingChallenge> consume(String rawTicket) {
            return Optional.empty();
        }
    }
}
