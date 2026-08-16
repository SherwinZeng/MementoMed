package com.sherwinzeng.mementomed.identity.interfaces.rest.account;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import com.sherwinzeng.mementomed.identity.application.account.UpdateIdentityAccountProfileCommand;
import com.sherwinzeng.mementomed.identity.domain.profile.ClinicalTrainingStage;
import com.sherwinzeng.mementomed.identity.domain.profile.PrimaryMedicalDepartment;

/**
 * Request body for revising the current account profile.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param displayName user-facing account nickname
 * @param clinicalTrainingStage current clinical training stage code
 * @param primaryDepartment primary medical department code
 */
@Schema(description = "Current account personal profile update request")
public record UpdateIdentityAccountProfileRequest(
        @NotBlank
        @Size(max = 40)
        @Schema(description = "User-facing account nickname", example = "Sherwin")
        String displayName,

        @NotBlank
        @Pattern(regexp = "medical_student|clinical_intern|resident_physician|practicing_clinician")
        @Schema(
                description = "Current clinical training stage",
                example = "resident_physician"
        )
        String clinicalTrainingStage,

        @NotBlank
        @Pattern(regexp = "cardiovascular_medicine|neurology|laboratory_medicine|medical_imaging|obstetrics_and_gynecology")
        @Schema(
                description = "Primary medical department used for study personalization",
                example = "cardiovascular_medicine"
        )
        String primaryDepartment
) {
    /**
     * Converts this transport request into an application command.
     *
     * @return account profile update command
     */
    public UpdateIdentityAccountProfileCommand toCommand() {
        return new UpdateIdentityAccountProfileCommand(
                displayName.trim(),
                ClinicalTrainingStage.fromCode(clinicalTrainingStage),
                PrimaryMedicalDepartment.fromCode(primaryDepartment)
        );
    }
}
