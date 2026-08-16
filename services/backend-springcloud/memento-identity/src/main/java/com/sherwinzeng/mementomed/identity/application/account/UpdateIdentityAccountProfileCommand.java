package com.sherwinzeng.mementomed.identity.application.account;

import java.util.Objects;

import com.sherwinzeng.mementomed.identity.domain.profile.ClinicalTrainingStage;
import com.sherwinzeng.mementomed.identity.domain.profile.PrimaryMedicalDepartment;

/**
 * Command for revising account-owned personal and medical learning information.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param displayName user-facing account nickname
 * @param clinicalTrainingStage current medical training stage
 * @param primaryMedicalDepartment primary department for study personalization
 */
public record UpdateIdentityAccountProfileCommand(
        String displayName,
        ClinicalTrainingStage clinicalTrainingStage,
        PrimaryMedicalDepartment primaryMedicalDepartment
) {
    /** Creates a validated account profile update command. */
    public UpdateIdentityAccountProfileCommand {
        Objects.requireNonNull(displayName, "displayName must not be null");
        Objects.requireNonNull(clinicalTrainingStage, "clinicalTrainingStage must not be null");
        Objects.requireNonNull(primaryMedicalDepartment, "primaryMedicalDepartment must not be null");
    }
}
