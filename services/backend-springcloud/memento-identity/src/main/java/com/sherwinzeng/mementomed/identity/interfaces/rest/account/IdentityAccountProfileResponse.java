package com.sherwinzeng.mementomed.identity.interfaces.rest.account;

import java.time.Instant;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

import com.sherwinzeng.mementomed.identity.application.account.IdentityAccountProfile;

/**
 * Response body for the current identity account profile.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param publicUserId non-sequential Memento Med user identifier exposed to clients
 * @param displayName user-facing display name
 * @param avatarUrl optional user avatar URL
 * @param accountStatus local account status code
 * @param registrationProvider provider that created the local account
 * @param lastLoginAt latest successful application login time
 * @param phoneBound whether a phone credential is bound
 * @param trustedDeviceEnabled whether the current device is trusted
 * @param boundProviders provider bindings owned by the account
 * @param clinicalTrainingStage optional clinical training stage code
 * @param primaryDepartment optional primary medical department code
 */
@Schema(description = "Current identity account profile response")
public record IdentityAccountProfileResponse(
        @Schema(description = "Public Memento Med user identifier", example = "usr_dev_mingming")
        String publicUserId,

        @Schema(description = "User-facing display name", example = "Memento Med Dev Learner")
        String displayName,

        @Schema(description = "Optional user avatar URL")
        String avatarUrl,

        @Schema(description = "Local account status", example = "ENABLED")
        String accountStatus,

        @Schema(description = "Registration provider", example = "DEV")
        String registrationProvider,

        @Schema(description = "Latest successful application login time")
        Instant lastLoginAt,

        @Schema(description = "Whether a phone credential is bound", example = "false")
        boolean phoneBound,

        @Schema(description = "Whether the current device is trusted", example = "false")
        boolean trustedDeviceEnabled,

        @Schema(description = "Provider bindings owned by the account")
        List<String> boundProviders,

        @Schema(description = "Optional clinical training stage code", nullable = true)
        String clinicalTrainingStage,

        @Schema(description = "Optional primary medical department code", nullable = true)
        String primaryDepartment
) {
    /**
     * Builds a REST response from the application profile read model.
     *
     * @param profile application profile read model
     * @return REST response body
     */
    public static IdentityAccountProfileResponse from(IdentityAccountProfile profile) {
        return new IdentityAccountProfileResponse(
                profile.publicUserId(),
                profile.displayName(),
                profile.avatarUrl(),
                profile.accountStatus(),
                profile.registrationProvider(),
                profile.lastLoginAt(),
                profile.phoneBound(),
                profile.trustedDeviceEnabled(),
                profile.boundProviders(),
                profile.clinicalTrainingStage(),
                profile.primaryDepartment()
        );
    }
}
