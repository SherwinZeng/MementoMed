package com.sherwinzeng.mementomed.identity.domain.profile;

import java.util.Objects;

/**
 * Medical learning attributes associated with one canonical Memento Med account.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param id learner profile persistence identifier
 * @param userId canonical identity user identifier
 * @param clinicalTrainingStage current clinical training stage
 * @param primaryMedicalDepartment primary department used for study personalization
 */
public record MedicalLearnerProfile(
        Long id,
        Long userId,
        ClinicalTrainingStage clinicalTrainingStage,
        PrimaryMedicalDepartment primaryMedicalDepartment
) {
    /** Creates a validated medical learner profile. */
    public MedicalLearnerProfile {
        Objects.requireNonNull(userId, "userId must not be null");
        Objects.requireNonNull(clinicalTrainingStage, "clinicalTrainingStage must not be null");
        Objects.requireNonNull(primaryMedicalDepartment, "primaryMedicalDepartment must not be null");
    }

    /**
     * Creates the first medical learner profile for an identity account.
     *
     * @param userId canonical identity user identifier
     * @param clinicalTrainingStage selected clinical training stage
     * @param primaryMedicalDepartment selected primary medical department
     * @return unsaved medical learner profile
     */
    public static MedicalLearnerProfile register(
            Long userId,
            ClinicalTrainingStage clinicalTrainingStage,
            PrimaryMedicalDepartment primaryMedicalDepartment
    ) {
        return new MedicalLearnerProfile(null, userId, clinicalTrainingStage, primaryMedicalDepartment);
    }

    /**
     * Replaces learner attributes while retaining the canonical account relationship.
     *
     * @param newClinicalTrainingStage selected clinical training stage
     * @param newPrimaryMedicalDepartment selected primary medical department
     * @return updated medical learner profile
     */
    public MedicalLearnerProfile revise(
            ClinicalTrainingStage newClinicalTrainingStage,
            PrimaryMedicalDepartment newPrimaryMedicalDepartment
    ) {
        return new MedicalLearnerProfile(
                id,
                userId,
                newClinicalTrainingStage,
                newPrimaryMedicalDepartment
        );
    }
}
