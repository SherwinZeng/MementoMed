package com.sherwinzeng.mementomed.identity.interfaces.rest.auth;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sherwinzeng.mementomed.identity.application.auth.AlipaySandboxLoginApplicationService;
import com.sherwinzeng.mementomed.identity.application.auth.AlipaySandboxLoginResult;
import com.sherwinzeng.mementomed.identity.application.common.MessageLocalizer;
import com.sherwinzeng.mementomed.identity.interfaces.rest.common.ApiResponse;

/**
 * REST APIs for Alipay sandbox authentication.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@RestController
@RequestMapping("/api/v1/identity/auth/alipay")
@Tag(name = "Alipay Authentication", description = "Alipay sandbox login APIs for Memento Med")
public class AlipayAuthController {
    private final AlipaySandboxLoginApplicationService alipaySandboxLoginApplicationService;
    private final MessageLocalizer messageLocalizer;

    @Autowired
    public AlipayAuthController(
            AlipaySandboxLoginApplicationService alipaySandboxLoginApplicationService,
            MessageLocalizer messageLocalizer
    ) {
        this.alipaySandboxLoginApplicationService = alipaySandboxLoginApplicationService;
        this.messageLocalizer = messageLocalizer;
    }

    /**
     * Verifies an Alipay sandbox authorization code.
     *
     * @param request sandbox login request
     * @return verified Alipay login identity
     */
    @PostMapping("/sandbox-login")
    @Operation(
            summary = "Verify Alipay sandbox login",
            description = "Exchanges an Alipay sandbox authorization code for a verified provider identity."
    )
    public ApiResponse<AlipaySandboxLoginResponse> sandboxLogin(
            @Valid @RequestBody AlipaySandboxLoginRequest request
    ) {
        AlipaySandboxLoginResult result = alipaySandboxLoginApplicationService.login(request.toCommand());
        return ApiResponse.success(
                AlipaySandboxLoginResponse.from(result, messageLocalizer),
                messageLocalizer.resolve("api.response.success")
        );
    }
}
