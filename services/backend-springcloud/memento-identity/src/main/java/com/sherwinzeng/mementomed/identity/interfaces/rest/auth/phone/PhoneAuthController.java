package com.sherwinzeng.mementomed.identity.interfaces.rest.auth.phone;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sherwinzeng.mementomed.common.application.i18n.MessageLocalizer;
import com.sherwinzeng.mementomed.common.interfaces.rest.ApiResponse;
import com.sherwinzeng.mementomed.identity.application.auth.phone.PhoneSmsCodeResult;
import com.sherwinzeng.mementomed.identity.application.auth.phone.PhoneSmsLoginApplicationService;
import com.sherwinzeng.mementomed.identity.application.auth.phone.PhoneSmsLoginResult;
import com.sherwinzeng.mementomed.identity.interfaces.rest.auth.common.IdentityLoginTokenResponse;

/**
 * REST APIs for phone SMS verification authentication.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@RestController
@RequestMapping("/api/v1/identity/auth/phone")
@Tag(name = "Phone Authentication", description = "Phone SMS verification login APIs for Memento Med")
public class PhoneAuthController {
    private final PhoneSmsLoginApplicationService phoneSmsLoginApplicationService;
    private final MessageLocalizer messageLocalizer;

    @Autowired
    public PhoneAuthController(
            PhoneSmsLoginApplicationService phoneSmsLoginApplicationService,
            MessageLocalizer messageLocalizer
    ) {
        this.phoneSmsLoginApplicationService = phoneSmsLoginApplicationService;
        this.messageLocalizer = messageLocalizer;
    }

    /**
     * Sends a phone SMS verification code after mobile slide verification.
     *
     * @param request phone SMS code request
     * @return SMS send result
     */
    @PostMapping("/sms-code")
    @Operation(
            summary = "Send phone SMS verification code",
            description = "Sends an SMS verification code after the mobile slide captcha succeeds."
    )
    public ApiResponse<PhoneSmsCodeResponse> sendSmsCode(
            @Valid @RequestBody PhoneSmsCodeRequest request
    ) {
        PhoneSmsCodeResult result = phoneSmsLoginApplicationService.sendSmsCode(request.toCommand());
        return ApiResponse.success(
                PhoneSmsCodeResponse.from(result),
                messageLocalizer.resolve("api.response.success")
        );
    }

    /**
     * Verifies a phone SMS code and issues local Memento Med tokens.
     *
     * @param request phone SMS login request
     * @return issued Memento Med login tokens
     */
    @PostMapping("/login")
    @Operation(
            summary = "Login with phone SMS verification code",
            description = "Verifies a phone SMS code and issues Memento Med access and refresh tokens."
    )
    public ApiResponse<IdentityLoginTokenResponse> login(
            @Valid @RequestBody PhoneSmsLoginRequest request
    ) {
        PhoneSmsLoginResult result = phoneSmsLoginApplicationService.login(request.toCommand());
        return ApiResponse.success(
                IdentityLoginTokenResponse.fromPhoneSms(result, messageLocalizer),
                messageLocalizer.resolve("api.response.success")
        );
    }
}
