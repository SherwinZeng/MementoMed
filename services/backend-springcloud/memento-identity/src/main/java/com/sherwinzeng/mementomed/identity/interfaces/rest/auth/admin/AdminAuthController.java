package com.sherwinzeng.mementomed.identity.interfaces.rest.auth.admin;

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

/**
 * Gateway-authorized token lifecycle APIs for the internal administration workstation.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@RestController
@RequestMapping("/api/v1/identity/auth/admin")
@Tag(name = "Administration Authentication", description = "Gateway-authorized administration token APIs")
public class AdminAuthController {
    private final DevLoginApplicationService devLoginApplicationService;
    private final MessageLocalizer messageLocalizer;

    @Autowired
    public AdminAuthController(
            DevLoginApplicationService devLoginApplicationService,
            MessageLocalizer messageLocalizer
    ) {
        this.devLoginApplicationService = devLoginApplicationService;
        this.messageLocalizer = messageLocalizer;
    }

    /**
     * Issues a development administration token after gateway allowlist and credential checks.
     *
     * @param request sanitized workstation information
     * @return issued administration token pair
     */
    @PostMapping("/dev-login")
    @Operation(
            summary = "Issue a development administration token",
            description = "Requires gateway source allowlisting and private credential verification."
    )
    public ApiResponse<AdminAccessTokenResponse> devLogin(
            @Valid @RequestBody AdminDevLoginRequest request
    ) {
        DevLoginResult result = devLoginApplicationService.login(request.toCommand());
        return ApiResponse.success(
                AdminAccessTokenResponse.from(result),
                messageLocalizer.resolve("api.response.success")
        );
    }
}
