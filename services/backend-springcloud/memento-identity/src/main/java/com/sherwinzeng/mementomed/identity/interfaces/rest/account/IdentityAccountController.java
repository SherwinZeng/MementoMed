package com.sherwinzeng.mementomed.identity.interfaces.rest.account;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

import com.sherwinzeng.mementomed.common.application.i18n.MessageLocalizer;
import com.sherwinzeng.mementomed.common.interfaces.rest.ApiResponse;
import com.sherwinzeng.mementomed.identity.application.account.IdentityAccountProfile;
import com.sherwinzeng.mementomed.identity.application.account.IdentityAccountProfileApplicationService;
import com.sherwinzeng.mementomed.identity.application.account.AccountProfileException;
import com.sherwinzeng.mementomed.identity.application.account.IdentityAccountAvatarApplicationService;
import com.sherwinzeng.mementomed.identity.application.account.IdentityAvatarUploadResult;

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
    private final IdentityAccountAvatarApplicationService identityAccountAvatarApplicationService;
    private final MessageLocalizer messageLocalizer;

    @Autowired
    public IdentityAccountController(
            IdentityAccountProfileApplicationService identityAccountProfileApplicationService,
            IdentityAccountAvatarApplicationService identityAccountAvatarApplicationService,
            MessageLocalizer messageLocalizer
    ) {
        this.identityAccountProfileApplicationService = identityAccountProfileApplicationService;
        this.identityAccountAvatarApplicationService = identityAccountAvatarApplicationService;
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
        IdentityAccountProfile profile = identityAccountProfileApplicationService.getProfile(
                jwt.getSubject(),
                jwt.getClaimAsString("device_id")
        );
        return ApiResponse.success(
                IdentityAccountProfileResponse.from(profile),
                messageLocalizer.resolve("api.response.success")
        );
    }

    /**
     * Revises personal information owned by the current account.
     *
     * @param jwt verified Memento Med access token
     * @param request validated personal profile request
     * @return refreshed current account profile
     */
    @PutMapping("/profile")
    @Operation(
            summary = "Update current identity profile",
            description = "Updates the account nickname, clinical training stage, and primary medical department."
    )
    public ApiResponse<IdentityAccountProfileResponse> updateProfile(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody UpdateIdentityAccountProfileRequest request
    ) {
        IdentityAccountProfile profile = identityAccountProfileApplicationService.updateProfile(
                jwt.getSubject(),
                jwt.getClaimAsString("device_id"),
                request.toCommand()
        );
        return ApiResponse.success(
                IdentityAccountProfileResponse.from(profile),
                messageLocalizer.resolve("identity.account.profile.update.success")
        );
    }

    /**
     * Uploads and persists the current user's account avatar.
     *
     * @param jwt verified Memento Med access token
     * @param file JPG, PNG, or WEBP avatar no larger than five megabytes
     * @return uploaded avatar URL
     */
    @PostMapping(value = "/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(
            summary = "Upload current account avatar",
            description = "Validates an account avatar, stores it in Aliyun OSS, and updates identity persistence."
    )
    public ApiResponse<IdentityAvatarUploadResponse> uploadAvatar(
            @AuthenticationPrincipal Jwt jwt,
            @RequestPart("file") MultipartFile file
    ) {
        try {
            IdentityAvatarUploadResult result = identityAccountAvatarApplicationService.uploadAvatar(
                    jwt.getSubject(),
                    file.getInputStream(),
                    file.getSize()
            );
            return ApiResponse.success(
                    IdentityAvatarUploadResponse.from(result),
                    messageLocalizer.resolve("identity.avatar.upload.success")
            );
        } catch (IOException exception) {
            throw new AccountProfileException(
                    "IDENTITY_AVATAR_READ_FAILED",
                    messageLocalizer.resolve("identity.avatar.upload.failed"),
                    exception
            );
        }
    }
}
