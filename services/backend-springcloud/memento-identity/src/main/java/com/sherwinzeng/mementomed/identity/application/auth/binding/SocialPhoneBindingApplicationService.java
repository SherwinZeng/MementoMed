package com.sherwinzeng.mementomed.identity.application.auth.binding;

import java.time.Instant;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.sherwinzeng.mementomed.identity.application.auth.SocialLoginException;
import com.sherwinzeng.mementomed.identity.application.auth.phone.PhoneNumberProtector;
import com.sherwinzeng.mementomed.identity.application.auth.phone.PhoneSmsLoginResult;
import com.sherwinzeng.mementomed.identity.application.auth.phone.PhoneVerificationCodeRepository;
import com.sherwinzeng.mementomed.identity.application.auth.phone.PhoneVerificationContext;
import com.sherwinzeng.mementomed.identity.domain.phone.PhoneNumber;
import com.sherwinzeng.mementomed.identity.domain.phone.ProtectedPhoneNumber;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUser;

/**
 * Orchestrates mandatory phone verification after the first social OAuth login.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Service
public class SocialPhoneBindingApplicationService {
    private final SocialBindingTicketStore socialBindingTicketStore;
    private final PhoneNumberProtector phoneNumberProtector;
    private final PhoneVerificationCodeRepository verificationCodeRepository;
    private final SocialPhoneBindingTransactionService transactionService;
    private final SocialAvatarImportApplicationService avatarImportApplicationService;

    @Autowired
    public SocialPhoneBindingApplicationService(
            SocialBindingTicketStore socialBindingTicketStore,
            PhoneNumberProtector phoneNumberProtector,
            PhoneVerificationCodeRepository verificationCodeRepository,
            SocialPhoneBindingTransactionService transactionService,
            SocialAvatarImportApplicationService avatarImportApplicationService
    ) {
        this.socialBindingTicketStore = Objects.requireNonNull(socialBindingTicketStore, "socialBindingTicketStore must not be null");
        this.phoneNumberProtector = Objects.requireNonNull(phoneNumberProtector, "phoneNumberProtector must not be null");
        this.verificationCodeRepository = Objects.requireNonNull(verificationCodeRepository, "verificationCodeRepository must not be null");
        this.transactionService = Objects.requireNonNull(transactionService, "transactionService must not be null");
        this.avatarImportApplicationService = Objects.requireNonNull(
                avatarImportApplicationService,
                "avatarImportApplicationService must not be null"
        );
    }

    /**
     * Consumes the binding ticket and template-100004 SMS code, then issues the first session.
     *
     * @param command social phone binding command
     * @return authenticated application login result
     */
    public PhoneSmsLoginResult complete(SocialPhoneBindingCommand command) {
        validateText(command.bindingTicket(), "SOCIAL_BINDING_TICKET_REQUIRED", "Social binding ticket is required.");
        validateText(command.verificationCode(), "PHONE_SMS_CODE_REQUIRED", "SMS verification code is required.");
        PhoneNumber phoneNumber = normalizePhoneNumber(command.phoneNumber());
        ProtectedPhoneNumber protectedPhoneNumber = phoneNumberProtector.protect(phoneNumber);
        SocialBindingChallenge challenge = socialBindingTicketStore.find(command.bindingTicket())
                .orElseThrow(this::invalidTicket);
        String verificationContext = PhoneVerificationContext.socialBinding(
                protectedPhoneNumber.phoneNumberHash(),
                command.bindingTicket()
        );
        if (!verificationCodeRepository.consumeSmsCode(verificationContext, command.verificationCode())) {
            throw new SocialLoginException("PHONE_SMS_CODE_INVALID", "SMS verification code is invalid or expired.");
        }
        SocialBindingChallenge consumedChallenge = socialBindingTicketStore.consume(command.bindingTicket())
                .orElseThrow(this::invalidTicket);
        if (!consumedChallenge.equals(challenge)) {
            throw invalidTicket();
        }

        SocialPhoneBindingTransactionResult result = transactionService.complete(
                consumedChallenge,
                protectedPhoneNumber,
                Instant.now()
        );
        IdentityUser user = avatarImportApplicationService.importIfAbsent(
                result.user(),
                consumedChallenge.providerAvatarUrl()
        );
        return PhoneSmsLoginResult.authenticated(
                result.principal(),
                user,
                result.newUser(),
                result.tokens()
        );
    }

    private PhoneNumber normalizePhoneNumber(String value) {
        try {
            return PhoneNumber.from(value);
        } catch (IllegalArgumentException exception) {
            throw new SocialLoginException("PHONE_NUMBER_INVALID", "Phone number is invalid.", exception);
        }
    }

    private void validateText(String value, String code, String message) {
        if (!StringUtils.hasText(value)) {
            throw new SocialLoginException(code, message);
        }
    }

    private SocialLoginException invalidTicket() {
        return new SocialLoginException(
                "SOCIAL_BINDING_TICKET_INVALID",
                "Social binding ticket is invalid, expired, or already used."
        );
    }
}
