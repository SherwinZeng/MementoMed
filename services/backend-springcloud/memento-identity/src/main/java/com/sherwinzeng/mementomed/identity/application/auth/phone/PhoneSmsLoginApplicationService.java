package com.sherwinzeng.mementomed.identity.application.auth.phone;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.sherwinzeng.mementomed.identity.application.auth.SocialLoginException;
import com.sherwinzeng.mementomed.identity.application.auth.binding.SocialBindingTicketStore;
import com.sherwinzeng.mementomed.identity.application.auth.session.AuthenticatedSessionApplicationService;
import com.sherwinzeng.mementomed.identity.domain.auth.IssuedLoginTokens;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginPrincipal;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginProvider;
import com.sherwinzeng.mementomed.identity.domain.phone.PhoneCredential;
import com.sherwinzeng.mementomed.identity.domain.phone.PhoneCredentialRepository;
import com.sherwinzeng.mementomed.identity.domain.phone.PhoneNumber;
import com.sherwinzeng.mementomed.identity.domain.phone.ProtectedPhoneNumber;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUser;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUserRepository;
import com.sherwinzeng.mementomed.identity.domain.user.PublicUserIdGenerator;

/**
 * Application service for slide-protected phone SMS verification login.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Service
public class PhoneSmsLoginApplicationService {
    private static final int SMS_CODE_BOUND = 1_000_000;
    private static final int SMS_CODE_LENGTH = 6;

    private final IdentityUserRepository identityUserRepository;
    private final PhoneCredentialRepository phoneCredentialRepository;
    private final AuthenticatedSessionApplicationService authenticatedSessionService;
    private final PhoneNumberProtector phoneNumberProtector;
    private final PhoneVerificationCodeRepository verificationCodeRepository;
    private final PhoneVerificationCodeSender verificationCodeSender;
    private final PublicUserIdGenerator publicUserIdGenerator;
    private final PhoneSmsLoginProperties properties;
    private final SocialBindingTicketStore socialBindingTicketStore;
    private final SecureRandom secureRandom = new SecureRandom();

    @Autowired
    public PhoneSmsLoginApplicationService(
            IdentityUserRepository identityUserRepository,
            PhoneCredentialRepository phoneCredentialRepository,
            AuthenticatedSessionApplicationService authenticatedSessionService,
            PhoneNumberProtector phoneNumberProtector,
            PhoneVerificationCodeRepository verificationCodeRepository,
            PhoneVerificationCodeSender verificationCodeSender,
            PublicUserIdGenerator publicUserIdGenerator,
            PhoneSmsLoginProperties properties,
            SocialBindingTicketStore socialBindingTicketStore
    ) {
        this.identityUserRepository = Objects.requireNonNull(identityUserRepository, "identityUserRepository must not be null");
        this.phoneCredentialRepository = Objects.requireNonNull(phoneCredentialRepository, "phoneCredentialRepository must not be null");
        this.authenticatedSessionService = Objects.requireNonNull(
                authenticatedSessionService,
                "authenticatedSessionService must not be null"
        );
        this.phoneNumberProtector = Objects.requireNonNull(phoneNumberProtector, "phoneNumberProtector must not be null");
        this.verificationCodeRepository = Objects.requireNonNull(verificationCodeRepository, "verificationCodeRepository must not be null");
        this.verificationCodeSender = Objects.requireNonNull(verificationCodeSender, "verificationCodeSender must not be null");
        this.publicUserIdGenerator = Objects.requireNonNull(publicUserIdGenerator, "publicUserIdGenerator must not be null");
        this.properties = Objects.requireNonNull(properties, "properties must not be null");
        this.socialBindingTicketStore = Objects.requireNonNull(
                socialBindingTicketStore,
                "socialBindingTicketStore must not be null"
        );
    }

    /**
     * Sends an SMS verification code after mobile slide verification.
     *
     * @param command phone SMS code command
     * @return SMS code send result
     */
    public PhoneSmsCodeResult sendSmsCode(PhoneSmsCodeCommand command) {
        validateEnabled();
        PhoneNumber phoneNumber = normalizePhoneNumber(command.phoneNumber());
        ProtectedPhoneNumber protectedPhoneNumber = phoneNumberProtector.protect(phoneNumber);
        PhoneVerificationPurpose purpose = command.purpose() == null
                ? PhoneVerificationPurpose.LOGIN
                : command.purpose();
        validateVerificationPurpose(purpose, command.bindingTicket());
        if (!command.slideVerified()) {
            throw new SocialLoginException(
                    "PHONE_SLIDE_VERIFICATION_REQUIRED",
                    "Mobile slide verification must succeed before sending an SMS code."
            );
        }
        if (verificationCodeRepository.isSmsSendLocked(protectedPhoneNumber.phoneNumberHash())) {
            throw new SocialLoginException("PHONE_SMS_SEND_TOO_FREQUENT", "Phone SMS verification code was sent too frequently.");
        }

        String verificationCode = randomSmsCode();
        String verificationContext = verificationContext(
                protectedPhoneNumber.phoneNumberHash(),
                purpose,
                command.bindingTicket()
        );
        verificationCodeSender.send(
                phoneNumber,
                verificationCode,
                protectedPhoneNumber.phoneNumberHash(),
                purpose
        );
        Duration codeTtl = Duration.ofMinutes(properties.getCodeValidMinutes());
        Duration lockTtl = Duration.ofSeconds(properties.getSendIntervalSeconds());
        verificationCodeRepository.saveSmsCode(verificationContext, verificationCode, codeTtl);
        verificationCodeRepository.lockSmsSend(protectedPhoneNumber.phoneNumberHash(), lockTtl);
        return new PhoneSmsCodeResult(
                true,
                codeTtl.toSeconds(),
                lockTtl.toSeconds(),
                properties.isDebugCodeInResponse() ? verificationCode : null
        );
    }

    /**
     * Verifies an SMS code and issues Memento Med login tokens.
     *
     * @param command phone SMS login command
     * @return authenticated phone login result
     */
    @Transactional
    public PhoneSmsLoginResult login(PhoneSmsLoginCommand command) {
        validateEnabled();
        PhoneNumber phoneNumber = normalizePhoneNumber(command.phoneNumber());
        validateText(command.verificationCode(), "PHONE_SMS_CODE_REQUIRED", "SMS verification code is required.");
        ProtectedPhoneNumber protectedPhoneNumber = phoneNumberProtector.protect(phoneNumber);
        if (!verificationCodeRepository.consumeSmsCode(
                protectedPhoneNumber.phoneNumberHash(),
                command.verificationCode()
        )) {
            throw new SocialLoginException("PHONE_SMS_CODE_INVALID", "SMS verification code is invalid or expired.");
        }

        Instant loginTime = Instant.now();
        LoginIdentity loginIdentity = loadOrCreateLocalIdentity(protectedPhoneNumber, loginTime);
        SocialLoginPrincipal principal = new SocialLoginPrincipal(
                SocialLoginProvider.PHONE,
                protectedPhoneNumber.phoneNumberHash(),
                false,
                0,
                0
        );
        IssuedLoginTokens tokens = authenticatedSessionService.issue(
                loginIdentity.user(),
                principal,
                command.clientType(),
                command.deviceId(),
                command.deviceName(),
                loginTime
        );
        return PhoneSmsLoginResult.authenticated(principal, loginIdentity.user(), loginIdentity.newUser(), tokens);
    }

    private LoginIdentity loadOrCreateLocalIdentity(
            ProtectedPhoneNumber protectedPhoneNumber,
            Instant loginTime
    ) {
        return phoneCredentialRepository.findByPhoneNumberHash(protectedPhoneNumber.phoneNumberHash())
                .map(phoneCredential -> loginExistingUser(phoneCredential, loginTime))
                .orElseGet(() -> createUserAndPhoneCredential(protectedPhoneNumber, loginTime));
    }

    private LoginIdentity loginExistingUser(PhoneCredential phoneCredential, Instant loginTime) {
        IdentityUser user = identityUserRepository.findById(phoneCredential.userId())
                .orElseThrow(() -> new SocialLoginException(
                        "LOCAL_IDENTITY_MISSING",
                        "Phone credential points to a missing local Memento Med user."
                ));
        if (!user.accountStatus().canIssueLoginTokens() || !phoneCredential.verified()) {
            throw new SocialLoginException(
                    "LOCAL_IDENTITY_DISABLED",
                    "Local Memento Med user cannot receive phone login tokens."
            );
        }
        IdentityUser savedUser = identityUserRepository.save(user.markLoggedIn(loginTime));
        phoneCredentialRepository.save(phoneCredential.markLoggedIn(loginTime));
        return new LoginIdentity(savedUser, false);
    }

    private LoginIdentity createUserAndPhoneCredential(
            ProtectedPhoneNumber protectedPhoneNumber,
            Instant loginTime
    ) {
        IdentityUser savedUser = identityUserRepository.save(IdentityUser.registerPhoneUser(
                publicUserIdGenerator.generate(),
                properties.getDisplayName(),
                loginTime
        ));
        phoneCredentialRepository.save(PhoneCredential.bind(savedUser.id(), protectedPhoneNumber, loginTime));
        return new LoginIdentity(savedUser, true);
    }

    private PhoneNumber normalizePhoneNumber(String phoneNumber) {
        try {
            return PhoneNumber.from(phoneNumber);
        } catch (IllegalArgumentException ex) {
            throw new SocialLoginException("PHONE_NUMBER_INVALID", "Phone number is invalid.", ex);
        }
    }

    private void validateEnabled() {
        if (!properties.isEnabled()) {
            throw new SocialLoginException("PHONE_LOGIN_DISABLED", "Phone verification login is disabled.");
        }
        if (properties.getCodeValidMinutes() <= 0 || properties.getSendIntervalSeconds() <= 0) {
            throw new SocialLoginException(
                    "PHONE_LOGIN_CONFIGURATION_INVALID",
                    "Phone verification login timing properties must be positive."
            );
        }
        if (!StringUtils.hasText(properties.getDisplayName())) {
            throw new SocialLoginException(
                    "PHONE_LOGIN_CONFIGURATION_INVALID",
                    "Phone login default display name must not be blank."
            );
        }
    }

    private void validateText(String value, String code, String message) {
        if (!StringUtils.hasText(value)) {
            throw new SocialLoginException(code, message);
        }
    }

    private void validateVerificationPurpose(PhoneVerificationPurpose purpose, String bindingTicket) {
        if (purpose == PhoneVerificationPurpose.BIND_PHONE
                && socialBindingTicketStore.find(bindingTicket).isEmpty()) {
            throw new SocialLoginException(
                    "SOCIAL_BINDING_TICKET_INVALID",
                    "Social binding ticket is invalid or expired."
            );
        }
        if (purpose == PhoneVerificationPurpose.VERIFY_BOUND_PHONE) {
            throw new SocialLoginException(
                    "PHONE_VERIFICATION_PURPOSE_UNAVAILABLE",
                    "Existing phone verification must be requested from an authenticated account operation."
            );
        }
    }

    private String verificationContext(
            String phoneNumberHash,
            PhoneVerificationPurpose purpose,
            String bindingTicket
    ) {
        if (purpose == PhoneVerificationPurpose.BIND_PHONE) {
            return PhoneVerificationContext.socialBinding(phoneNumberHash, bindingTicket);
        }
        return PhoneVerificationContext.login(phoneNumberHash);
    }

    private String randomSmsCode() {
        return String.format("%0" + SMS_CODE_LENGTH + "d", secureRandom.nextInt(SMS_CODE_BOUND));
    }

    private record LoginIdentity(IdentityUser user, boolean newUser) {
    }
}
