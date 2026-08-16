package com.sherwinzeng.mementomed.identity.interfaces.rest.account;

import io.swagger.v3.oas.annotations.media.Schema;

import com.sherwinzeng.mementomed.identity.application.account.IdentityAvatarUploadResult;

/**
 * Response returned after the current account avatar is replaced.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param avatarUrl durable platform-managed avatar URL
 */
@Schema(description = "Identity avatar upload response")
public record IdentityAvatarUploadResponse(
        @Schema(description = "Durable public avatar URL")
        String avatarUrl
) {
    /**
     * Converts an application result into the REST response contract.
     *
     * @param result avatar upload application result
     * @return avatar upload REST response
     */
    public static IdentityAvatarUploadResponse from(IdentityAvatarUploadResult result) {
        return new IdentityAvatarUploadResponse(result.avatarUrl());
    }
}
