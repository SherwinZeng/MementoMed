package com.sherwinzeng.mementomed.identity.interfaces.rest.account.binding;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sherwinzeng.mementomed.common.application.i18n.MessageLocalizer;
import com.sherwinzeng.mementomed.common.interfaces.rest.ApiResponse;
import com.sherwinzeng.mementomed.identity.application.account.binding.AccountSocialAuthorizationResult;
import com.sherwinzeng.mementomed.identity.application.account.binding.AccountSocialBindingApplicationService;
import com.sherwinzeng.mementomed.identity.application.account.binding.AccountSocialBindingResult;
import com.sherwinzeng.mementomed.identity.application.auth.phone.PhoneSmsCodeResult;
import com.sherwinzeng.mementomed.identity.interfaces.rest.auth.phone.PhoneSmsCodeResponse;

/**
 * Authenticated APIs for binding and replacing social login identities.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@RestController
@RequestMapping("/api/v1/identity/account/social-bindings")
@Tag(name = "Identity Social Bindings", description = "Authenticated social login binding and rebinding APIs")
public class IdentitySocialBindingController {
    private final AccountSocialBindingApplicationService bindingApplicationService;
    private final MessageLocalizer messageLocalizer;

    @Autowired
    public IdentitySocialBindingController(
            AccountSocialBindingApplicationService bindingApplicationService,
            MessageLocalizer messageLocalizer
    ) {
        this.bindingApplicationService = bindingApplicationService;
        this.messageLocalizer = messageLocalizer;
    }

    /** Authorizes a provider and issues a one-time current-phone verification ticket. */
    @PostMapping("/authorization")
    @Operation(
            summary = "Authorize social provider for account binding",
            description = "Exchanges OAuth2 authorization and issues a short-lived ticket without changing bindings."
    )
    public ApiResponse<AccountSocialAuthorizationResponse> authorize(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody AccountSocialAuthorizationRequest request
    ) {
        AccountSocialAuthorizationResult result = bindingApplicationService.authorize(
                jwt.getSubject(),
                request.toCommand()
        );
        return ApiResponse.success(
                AccountSocialAuthorizationResponse.from(result),
                messageLocalizer.resolve("api.response.success")
        );
    }

    /** Sends template-100005 verification to the current account phone. */
    @PostMapping("/sms-code")
    @Operation(
            summary = "Send current-phone verification code",
            description = "Verifies the binding ticket and current phone before sending template 100005."
    )
    public ApiResponse<PhoneSmsCodeResponse> sendSmsCode(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody AccountSocialBindingSmsRequest request
    ) {
        PhoneSmsCodeResult result = bindingApplicationService.sendVerificationCode(
                jwt.getSubject(),
                request.toCommand()
        );
        return ApiResponse.success(
                PhoneSmsCodeResponse.from(result),
                messageLocalizer.resolve("api.response.success")
        );
    }

    /** Confirms current-phone ownership and persists the provider binding transaction. */
    @PostMapping("/confirm")
    @Operation(
            summary = "Confirm social account binding",
            description = "Consumes the SMS code and binding ticket, then binds or replaces the provider identity."
    )
    public ApiResponse<AccountSocialBindingResponse> confirm(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody AccountSocialBindingConfirmRequest request
    ) {
        AccountSocialBindingResult result = bindingApplicationService.confirm(
                jwt.getSubject(),
                request.toCommand()
        );
        return ApiResponse.success(
                AccountSocialBindingResponse.from(result),
                messageLocalizer.resolve("api.response.success")
        );
    }
}
