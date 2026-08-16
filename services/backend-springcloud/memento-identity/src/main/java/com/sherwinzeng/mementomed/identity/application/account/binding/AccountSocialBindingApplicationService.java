package com.sherwinzeng.mementomed.identity.application.account.binding;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.sherwinzeng.mementomed.identity.application.auth.SocialIdentityProtector;
import com.sherwinzeng.mementomed.identity.application.auth.SocialLoginException;
import com.sherwinzeng.mementomed.identity.application.auth.alipay.AlipayOAuthGateway;
import com.sherwinzeng.mementomed.identity.application.auth.apple.AppleAuthorizationGrant;
import com.sherwinzeng.mementomed.identity.application.auth.apple.AppleOAuthGateway;
import com.sherwinzeng.mementomed.identity.application.auth.binding.SocialAvatarImportApplicationService;
import com.sherwinzeng.mementomed.identity.application.auth.dev.DevLoginProperties;
import com.sherwinzeng.mementomed.identity.application.auth.dev.DevelopmentSocialPrincipalFactory;
import com.sherwinzeng.mementomed.identity.application.auth.phone.PhoneNumberRevealer;
import com.sherwinzeng.mementomed.identity.application.auth.phone.PhoneSmsCodeResult;
import com.sherwinzeng.mementomed.identity.application.auth.phone.PhoneSmsLoginProperties;
import com.sherwinzeng.mementomed.identity.application.auth.phone.PhoneVerificationCodeRepository;
import com.sherwinzeng.mementomed.identity.application.auth.phone.PhoneVerificationCodeSender;
import com.sherwinzeng.mementomed.identity.application.auth.phone.PhoneVerificationContext;
import com.sherwinzeng.mementomed.identity.application.auth.phone.PhoneVerificationPurpose;
import com.sherwinzeng.mementomed.identity.domain.auth.ProtectedSocialIdentity;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialAccount;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialAccountRepository;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginPrincipal;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginProvider;
import com.sherwinzeng.mementomed.identity.domain.phone.PhoneCredential;
import com.sherwinzeng.mementomed.identity.domain.phone.PhoneCredentialRepository;
import com.sherwinzeng.mementomed.identity.domain.phone.PhoneNumber;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUser;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUserRepository;

/**
 * Orchestrates OAuth authorization, current-phone verification, and social binding changes.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Service
public class AccountSocialBindingApplicationService {
    private static final int SMS_CODE_BOUND = 1_000_000;
    private static final int SMS_CODE_LENGTH = 6;

    private final IdentityUserRepository identityUserRepository;
    private final SocialAccountRepository socialAccountRepository;
    private final PhoneCredentialRepository phoneCredentialRepository;
    private final SocialIdentityProtector socialIdentityProtector;
    private final AlipayOAuthGateway alipayOAuthGateway;
    private final AppleOAuthGateway appleOAuthGateway;
    private final DevLoginProperties devLoginProperties;
    private final DevelopmentSocialPrincipalFactory developmentSocialPrincipalFactory;
    private final AccountSocialBindingTicketStore bindingTicketStore;
    private final AccountSocialBindingProperties bindingProperties;
    private final PhoneNumberRevealer phoneNumberRevealer;
    private final PhoneVerificationCodeRepository verificationCodeRepository;
    private final PhoneVerificationCodeSender verificationCodeSender;
    private final PhoneSmsLoginProperties phoneProperties;
    private final AccountSocialBindingTransactionService transactionService;
    private final SocialAvatarImportApplicationService avatarImportApplicationService;
    private final SecureRandom secureRandom = new SecureRandom();

    @Autowired
    public AccountSocialBindingApplicationService(
            IdentityUserRepository identityUserRepository,
            SocialAccountRepository socialAccountRepository,
            PhoneCredentialRepository phoneCredentialRepository,
            SocialIdentityProtector socialIdentityProtector,
            AlipayOAuthGateway alipayOAuthGateway,
            AppleOAuthGateway appleOAuthGateway,
            DevLoginProperties devLoginProperties,
            DevelopmentSocialPrincipalFactory developmentSocialPrincipalFactory,
            AccountSocialBindingTicketStore bindingTicketStore,
            AccountSocialBindingProperties bindingProperties,
            PhoneNumberRevealer phoneNumberRevealer,
            PhoneVerificationCodeRepository verificationCodeRepository,
            PhoneVerificationCodeSender verificationCodeSender,
            PhoneSmsLoginProperties phoneProperties,
            AccountSocialBindingTransactionService transactionService,
            SocialAvatarImportApplicationService avatarImportApplicationService
    ) {
        this.identityUserRepository = Objects.requireNonNull(identityUserRepository, "identityUserRepository must not be null");
        this.socialAccountRepository = Objects.requireNonNull(socialAccountRepository, "socialAccountRepository must not be null");
        this.phoneCredentialRepository = Objects.requireNonNull(phoneCredentialRepository, "phoneCredentialRepository must not be null");
        this.socialIdentityProtector = Objects.requireNonNull(socialIdentityProtector, "socialIdentityProtector must not be null");
        this.alipayOAuthGateway = Objects.requireNonNull(alipayOAuthGateway, "alipayOAuthGateway must not be null");
        this.appleOAuthGateway = Objects.requireNonNull(appleOAuthGateway, "appleOAuthGateway must not be null");
        this.devLoginProperties = Objects.requireNonNull(devLoginProperties, "devLoginProperties must not be null");
        this.developmentSocialPrincipalFactory = Objects.requireNonNull(
                developmentSocialPrincipalFactory,
                "developmentSocialPrincipalFactory must not be null"
        );
        this.bindingTicketStore = Objects.requireNonNull(bindingTicketStore, "bindingTicketStore must not be null");
        this.bindingProperties = Objects.requireNonNull(bindingProperties, "bindingProperties must not be null");
        this.phoneNumberRevealer = Objects.requireNonNull(phoneNumberRevealer, "phoneNumberRevealer must not be null");
        this.verificationCodeRepository = Objects.requireNonNull(verificationCodeRepository, "verificationCodeRepository must not be null");
        this.verificationCodeSender = Objects.requireNonNull(verificationCodeSender, "verificationCodeSender must not be null");
        this.phoneProperties = Objects.requireNonNull(phoneProperties, "phoneProperties must not be null");
        this.transactionService = Objects.requireNonNull(transactionService, "transactionService must not be null");
        this.avatarImportApplicationService = Objects.requireNonNull(
                avatarImportApplicationService,
                "avatarImportApplicationService must not be null"
        );
    }

    /**
     * Exchanges provider authorization and issues a current-phone verification ticket.
     *
     * @param publicUserId authenticated public user identifier
     * @param command provider authorization command
     * @return authorization result awaiting SMS verification
     */
    public AccountSocialAuthorizationResult authorize(
            String publicUserId,
            AccountSocialAuthorizationCommand command
    ) {
        IdentityUser user = requireEnabledUser(publicUserId);
        PhoneCredential phoneCredential = requireBoundPhone(user.id());
        PhoneNumber phoneNumber = revealPhoneNumber(phoneCredential);
        SocialLoginPrincipal principal = exchangeAuthorization(command);
        ProtectedSocialIdentity protectedIdentity = socialIdentityProtector.protect(principal);
        SocialAccount identityOwner = socialAccountRepository.findByProviderIdentityHash(
                principal.provider(),
                protectedIdentity.providerUserIdHash(),
                principal.sandbox()
        ).orElse(null);
        if (identityOwner != null && !identityOwner.userId().equals(user.id())) {
            throw new SocialLoginException(
                    "SOCIAL_ACCOUNT_CONFLICT",
                    "This provider account is already bound to another Memento Med account."
            );
        }
        AccountSocialBindingOperation operation = socialAccountRepository
                .findByUserIdAndProvider(user.id(), principal.provider())
                .isPresent()
                ? AccountSocialBindingOperation.REBIND
                : AccountSocialBindingOperation.BIND;
        AccountSocialBindingChallenge challenge = new AccountSocialBindingChallenge(
                user.id(),
                principal.provider(),
                protectedIdentity,
                principal.sandbox(),
                principal.providerDisplayName(),
                principal.providerAvatarUrl(),
                operation,
                phoneCredential.phoneNumberHash()
        );
        IssuedAccountSocialBindingTicket ticket = bindingTicketStore.issue(
                challenge,
                bindingProperties.getTicketTtl()
        );
        return new AccountSocialAuthorizationResult(
                principal.provider(),
                operation,
                ticket.value(),
                ticket.expiresIn(),
                phoneNumber.maskedNationalNumber()
        );
    }

    /**
     * Sends template-100005 verification to the current account phone.
     *
     * @param publicUserId authenticated public user identifier
     * @param command SMS verification command
     * @return SMS send result
     */
    public PhoneSmsCodeResult sendVerificationCode(
            String publicUserId,
            AccountSocialBindingSmsCommand command
    ) {
        IdentityUser user = requireEnabledUser(publicUserId);
        AccountSocialBindingChallenge challenge = requireTicket(command.bindingTicket(), user.id());
        if (!command.slideVerified()) {
            throw new SocialLoginException(
                    "PHONE_SLIDE_VERIFICATION_REQUIRED",
                    "Mobile slide verification must succeed before sending an SMS code."
            );
        }
        PhoneCredential phoneCredential = requireCurrentPhone(user.id(), challenge.currentPhoneNumberHash());
        PhoneNumber phoneNumber = revealPhoneNumber(phoneCredential);
        if (verificationCodeRepository.isSmsSendLocked(phoneCredential.phoneNumberHash())) {
            throw new SocialLoginException("PHONE_SMS_SEND_TOO_FREQUENT", "Phone SMS verification code was sent too frequently.");
        }

        String verificationCode = randomSmsCode();
        verificationCodeSender.send(
                phoneNumber,
                verificationCode,
                phoneCredential.phoneNumberHash(),
                PhoneVerificationPurpose.VERIFY_BOUND_PHONE
        );
        Duration codeTtl = Duration.ofMinutes(phoneProperties.getCodeValidMinutes());
        Duration lockTtl = Duration.ofSeconds(phoneProperties.getSendIntervalSeconds());
        verificationCodeRepository.saveSmsCode(
                PhoneVerificationContext.accountSocialBinding(
                        phoneCredential.phoneNumberHash(),
                        command.bindingTicket()
                ),
                verificationCode,
                codeTtl
        );
        verificationCodeRepository.lockSmsSend(phoneCredential.phoneNumberHash(), lockTtl);
        return new PhoneSmsCodeResult(
                true,
                codeTtl.toSeconds(),
                lockTtl.toSeconds(),
                phoneProperties.isDebugCodeInResponse() ? verificationCode : null
        );
    }

    /**
     * Verifies the current phone and completes the binding or rebinding transaction.
     *
     * @param publicUserId authenticated public user identifier
     * @param command confirmation command
     * @return completed binding result
     */
    public AccountSocialBindingResult confirm(
            String publicUserId,
            AccountSocialBindingConfirmCommand command
    ) {
        IdentityUser user = requireEnabledUser(publicUserId);
        validateText(command.verificationCode(), "PHONE_SMS_CODE_REQUIRED", "SMS verification code is required.");
        AccountSocialBindingChallenge challenge = requireTicket(command.bindingTicket(), user.id());
        PhoneCredential phoneCredential = requireCurrentPhone(user.id(), challenge.currentPhoneNumberHash());
        String verificationContext = PhoneVerificationContext.accountSocialBinding(
                phoneCredential.phoneNumberHash(),
                command.bindingTicket()
        );
        if (!verificationCodeRepository.consumeSmsCode(verificationContext, command.verificationCode())) {
            throw new SocialLoginException(
                    "ACCOUNT_PHONE_SMS_CODE_INVALID",
                    "SMS verification code is invalid or expired."
            );
        }
        AccountSocialBindingChallenge consumedChallenge = bindingTicketStore.consume(command.bindingTicket())
                .orElseThrow(this::invalidTicket);
        if (!consumedChallenge.equals(challenge) || !consumedChallenge.userId().equals(user.id())) {
            throw invalidTicket();
        }
        AccountSocialBindingResult result = transactionService.complete(
                consumedChallenge,
                Instant.now()
        );
        avatarImportApplicationService.importIfAbsent(user, consumedChallenge.providerAvatarUrl());
        return result;
    }

    private SocialLoginPrincipal exchangeAuthorization(AccountSocialAuthorizationCommand command) {
        if (command.developmentSimulation()) {
            if (!devLoginProperties.isEnabled()) {
                throw new SocialLoginException("DEV_LOGIN_DISABLED", "Development social authorization is disabled.");
            }
            return developmentSocialPrincipalFactory.create(command.provider());
        }
        if (command.provider() == SocialLoginProvider.ALIPAY) {
            return alipayOAuthGateway.exchangeAuthorizationCode(command.authorizationCode());
        }
        if (command.provider() == SocialLoginProvider.APPLE) {
            return appleOAuthGateway.authenticate(new AppleAuthorizationGrant(
                    command.authorizationCode(),
                    command.identityToken(),
                    command.rawNonce(),
                    command.givenName(),
                    command.familyName()
            ));
        }
        throw new SocialLoginException(
                "SOCIAL_PROVIDER_AUTHORIZATION_UNAVAILABLE",
                "This social provider authorization adapter is not configured yet."
        );
    }

    private IdentityUser requireEnabledUser(String publicUserId) {
        validateText(publicUserId, "IDENTITY_ACCOUNT_PROFILE_NOT_FOUND", "Memento Med account profile was not found.");
        IdentityUser user = identityUserRepository.findByPublicUserId(publicUserId.trim())
                .orElseThrow(() -> new SocialLoginException(
                        "IDENTITY_ACCOUNT_PROFILE_NOT_FOUND",
                        "Memento Med account profile was not found."
                ));
        if (!user.accountStatus().canIssueLoginTokens()) {
            throw new SocialLoginException("LOCAL_IDENTITY_DISABLED", "Local Memento Med user is disabled.");
        }
        return user;
    }

    private PhoneCredential requireBoundPhone(Long userId) {
        PhoneCredential credential = phoneCredentialRepository.findByUserId(userId)
                .orElseThrow(() -> new SocialLoginException(
                        "ACCOUNT_PHONE_NOT_BOUND",
                        "Bind a phone number before managing social login methods."
                ));
        if (!credential.verified()) {
            throw new SocialLoginException(
                    "ACCOUNT_PHONE_NOT_VERIFIED",
                    "Verify the bound phone number before managing social login methods."
            );
        }
        return credential;
    }

    private PhoneCredential requireCurrentPhone(Long userId, String expectedPhoneNumberHash) {
        PhoneCredential credential = phoneCredentialRepository.findByUserId(userId)
                .orElseThrow(() -> new SocialLoginException(
                        "ACCOUNT_PHONE_VERIFICATION_FAILED",
                        "The current account phone is no longer available."
                ));
        if (!credential.verified() || !credential.phoneNumberHash().equals(expectedPhoneNumberHash)) {
            throw new SocialLoginException(
                    "ACCOUNT_PHONE_CHANGED",
                    "The current account phone changed after provider authorization."
            );
        }
        return credential;
    }

    private AccountSocialBindingChallenge requireTicket(String rawTicket, Long userId) {
        validateText(rawTicket, "ACCOUNT_SOCIAL_BINDING_TICKET_REQUIRED", "Account binding ticket is required.");
        AccountSocialBindingChallenge challenge = bindingTicketStore.find(rawTicket)
                .orElseThrow(this::invalidTicket);
        if (!challenge.userId().equals(userId)) {
            throw invalidTicket();
        }
        return challenge;
    }

    private PhoneNumber revealPhoneNumber(PhoneCredential credential) {
        try {
            return phoneNumberRevealer.reveal(credential.phoneNumberEncrypted());
        } catch (IllegalArgumentException exception) {
            throw new SocialLoginException(
                    "IDENTITY_PHONE_RECOVERY_FAILED",
                    "Stored phone number could not be recovered.",
                    exception
            );
        }
    }

    private void validateText(String value, String code, String message) {
        if (!StringUtils.hasText(value)) {
            throw new SocialLoginException(code, message);
        }
    }

    private String randomSmsCode() {
        return String.format("%0" + SMS_CODE_LENGTH + "d", secureRandom.nextInt(SMS_CODE_BOUND));
    }

    private SocialLoginException invalidTicket() {
        return new SocialLoginException(
                "ACCOUNT_SOCIAL_BINDING_TICKET_INVALID",
                "Account binding ticket is invalid, expired, or already used."
        );
    }
}
