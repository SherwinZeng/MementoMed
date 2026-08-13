package com.sherwinzeng.mementomed.identity.interfaces.rest.auth.dev;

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
import com.sherwinzeng.mementomed.identity.application.auth.dev.DevLoginApplicationService;
import com.sherwinzeng.mementomed.identity.application.auth.dev.DevLoginResult;
import com.sherwinzeng.mementomed.identity.interfaces.rest.auth.common.IdentityLoginTokenResponse;

/**
 * REST APIs for development-only authentication.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@RestController
@RequestMapping("/api/v1/identity/auth")
@Tag(name = "Development Authentication", description = "Development-only login APIs for Memento Med")
public class DevAuthController {
    private final DevLoginApplicationService devLoginApplicationService;
    private final MessageLocalizer messageLocalizer;

    @Autowired
    public DevAuthController(
            DevLoginApplicationService devLoginApplicationService,
            MessageLocalizer messageLocalizer
    ) {
        this.devLoginApplicationService = devLoginApplicationService;
        this.messageLocalizer = messageLocalizer;
    }

    /**
     * Issues a local development login token pair.
     *
     * @param request development login request
     * @return issued Memento Med login tokens
     */
    @PostMapping("/dev-login")
    @Operation(
            summary = "Issue development login tokens",
            description = "Issues Memento Med login tokens for simulator and frontend integration only."
    )
    public ApiResponse<IdentityLoginTokenResponse> devLogin(
            @Valid @RequestBody DevLoginRequest request
    ) {
        DevLoginResult result = devLoginApplicationService.login(request.toCommand());
        return ApiResponse.success(
                IdentityLoginTokenResponse.fromDevelopment(result, messageLocalizer),
                messageLocalizer.resolve("api.response.success")
        );
    }
}
