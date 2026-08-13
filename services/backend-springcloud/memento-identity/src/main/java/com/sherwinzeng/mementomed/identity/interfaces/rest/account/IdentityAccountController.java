package com.sherwinzeng.mementomed.identity.interfaces.rest.account;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sherwinzeng.mementomed.common.application.i18n.MessageLocalizer;
import com.sherwinzeng.mementomed.common.interfaces.rest.ApiResponse;
import com.sherwinzeng.mementomed.identity.application.account.IdentityAccountProfile;
import com.sherwinzeng.mementomed.identity.application.account.IdentityAccountProfileApplicationService;

/**
 * REST APIs for the current identity account.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@RestController
@RequestMapping("/api/v1/identity/account")
@Tag(name = "Identity Account", description = "Current account APIs for Memento Med")
public class IdentityAccountController {
    private final IdentityAccountProfileApplicationService identityAccountProfileApplicationService;
    private final MessageLocalizer messageLocalizer;

    @Autowired
    public IdentityAccountController(
            IdentityAccountProfileApplicationService identityAccountProfileApplicationService,
            MessageLocalizer messageLocalizer
    ) {
        this.identityAccountProfileApplicationService = identityAccountProfileApplicationService;
        this.messageLocalizer = messageLocalizer;
    }

    /**
     * Gets the current account profile from the verified access token.
     *
     * @param jwt verified Memento Med access token
     * @return current account profile
     */
    @GetMapping("/profile")
    @Operation(
            summary = "Get current identity profile",
            description = "Loads the current Memento Med account profile from identity persistence."
    )
    public ApiResponse<IdentityAccountProfileResponse> profile(@AuthenticationPrincipal Jwt jwt) {
        IdentityAccountProfile profile = identityAccountProfileApplicationService.getProfile(jwt.getSubject());
        return ApiResponse.success(
                IdentityAccountProfileResponse.from(profile),
                messageLocalizer.resolve("api.response.success")
        );
    }
}
