package com.sherwinzeng.mementomed.identity.application.account;

import java.time.Instant;
import java.util.List;

/**
 * Read model for the current Memento Med identity account profile.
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
public record IdentityAccountProfile(
        String publicUserId,
        String displayName,
        String avatarUrl,
        String accountStatus,
        String registrationProvider,
        Instant lastLoginAt,
        boolean phoneBound,
        boolean trustedDeviceEnabled,
        List<String> boundProviders,
        String clinicalTrainingStage,
        String primaryDepartment
) {
}
