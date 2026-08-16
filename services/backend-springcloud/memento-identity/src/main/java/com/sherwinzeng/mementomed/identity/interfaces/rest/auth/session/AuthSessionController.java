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
import com.sherwinzeng.mementomed.identity.application.auth.session.TokenRefreshApplicationService;
import com.sherwinzeng.mementomed.identity.application.auth.session.TokenRefreshResult;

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
    private final TokenRefreshApplicationService tokenRefreshApplicationService;
    private final MessageLocalizer messageLocalizer;

    @Autowired
    public AuthSessionController(
            LogoutApplicationService logoutApplicationService,
            TokenRefreshApplicationService tokenRefreshApplicationService,
            MessageLocalizer messageLocalizer
    ) {
        this.logoutApplicationService = logoutApplicationService;
        this.tokenRefreshApplicationService = tokenRefreshApplicationService;
        this.messageLocalizer = messageLocalizer;
    }

    /**
     * Rotates the current refresh token and issues a replacement token pair.
     *
     * @param request refresh token rotation request
     * @return newly issued token pair
     */
    @PostMapping("/token/refresh")
    @Operation(
            summary = "Refresh application tokens",
            description = "Consumes the supplied refresh token once and returns a rotated token pair."
    )
    public ApiResponse<TokenRefreshResponse> refresh(
            @Valid @RequestBody TokenRefreshRequest request
    ) {
        TokenRefreshResult result = tokenRefreshApplicationService.refresh(request.toCommand());
        return ApiResponse.success(
                TokenRefreshResponse.from(result),
                messageLocalizer.resolve("identity.auth.refresh-token.success")
        );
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
