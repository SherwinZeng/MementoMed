package com.sherwinzeng.mementomed.identity.interfaces.rest.auth.apple;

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
import com.sherwinzeng.mementomed.identity.application.auth.apple.AppleLoginApplicationService;
import com.sherwinzeng.mementomed.identity.application.auth.social.VerifiedSocialLoginResult;
import com.sherwinzeng.mementomed.identity.interfaces.rest.auth.common.IdentityLoginTokenResponse;

/**
 * REST API for native Sign in with Apple authentication.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@RestController
@RequestMapping("/api/v1/identity/auth/apple")
@Tag(name = "Apple Authentication", description = "Native Sign in with Apple APIs for Memento Med")
public class AppleAuthController {
    private final AppleLoginApplicationService appleLoginApplicationService;
    private final MessageLocalizer messageLocalizer;

    @Autowired
    public AppleAuthController(
            AppleLoginApplicationService appleLoginApplicationService,
            MessageLocalizer messageLocalizer
    ) {
        this.appleLoginApplicationService = appleLoginApplicationService;
        this.messageLocalizer = messageLocalizer;
    }

    /** Verifies native Apple credentials and enters the canonical account flow. */
    @PostMapping("/login")
    @Operation(
            summary = "Sign in with Apple",
            description = "Validates Apple JWT claims and exchanges the one-time authorization code server-side."
    )
    public ApiResponse<IdentityLoginTokenResponse> login(
            @Valid @RequestBody AppleLoginRequest request
    ) {
        VerifiedSocialLoginResult result = appleLoginApplicationService.login(request.toCommand());
        return ApiResponse.success(
                IdentityLoginTokenResponse.fromVerifiedSocial(result, messageLocalizer),
                messageLocalizer.resolve("api.response.success")
        );
    }
}
