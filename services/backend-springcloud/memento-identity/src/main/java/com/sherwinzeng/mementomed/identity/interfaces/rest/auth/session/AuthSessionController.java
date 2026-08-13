package com.sherwinzeng.mementomed.identity.interfaces.rest.auth.session;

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
import com.sherwinzeng.mementomed.identity.application.auth.session.LogoutApplicationService;
import com.sherwinzeng.mementomed.identity.application.auth.session.LogoutResult;

/**
 * REST APIs for Memento Med login session lifecycle.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@RestController
@RequestMapping("/api/v1/identity/auth")
@Tag(name = "Authentication Session", description = "Login session logout and token lifecycle APIs for Memento Med")
public class AuthSessionController {
    private final LogoutApplicationService logoutApplicationService;
    private final MessageLocalizer messageLocalizer;

    @Autowired
    public AuthSessionController(
            LogoutApplicationService logoutApplicationService,
            MessageLocalizer messageLocalizer
    ) {
        this.logoutApplicationService = logoutApplicationService;
        this.messageLocalizer = messageLocalizer;
    }

    /**
     * Logs out the current device by revoking its refresh token.
     *
     * @param request logout request
     * @return logout result
     */
    @PostMapping("/logout")
    @Operation(
            summary = "Logout current device",
            description = "Revokes the current refresh token. The mobile client should clear local credentials after this request."
    )
    public ApiResponse<LogoutResponse> logout(
            @Valid @RequestBody LogoutRequest request
    ) {
        LogoutResult result = logoutApplicationService.logout(request.toCommand());
        return ApiResponse.success(
                LogoutResponse.from(result),
                messageLocalizer.resolve("api.response.success")
        );
    }
}
