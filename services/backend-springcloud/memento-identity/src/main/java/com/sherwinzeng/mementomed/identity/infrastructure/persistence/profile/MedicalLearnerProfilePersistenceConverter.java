package com.sherwinzeng.mementomed.identity.infrastructure.persistence.profile;

import com.sherwinzeng.mementomed.identity.domain.profile.ClinicalTrainingStage;
import com.sherwinzeng.mementomed.identity.domain.profile.MedicalLearnerProfile;
import com.sherwinzeng.mementomed.identity.domain.profile.PrimaryMedicalDepartment;

/**
 * Converts medical learner profiles between domain and persistence representations.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
final class MedicalLearnerProfilePersistenceConverter {
    private MedicalLearnerProfilePersistenceConverter() {
    }

    /** Converts a persistence entity into a domain profile. */
    static MedicalLearnerProfile toDomain(MedicalLearnerProfileEntity entity) {
        return new MedicalLearnerProfile(
                entity.getId(),
                entity.getUserId(),
                ClinicalTrainingStage.fromCode(entity.getClinicalTrainingStage()),
                PrimaryMedicalDepartment.fromCode(entity.getPrimaryDepartmentCode())
        );
    }

    /** Converts a domain profile into a persistence entity. */
    static MedicalLearnerProfileEntity toEntity(MedicalLearnerProfile profile) {
        MedicalLearnerProfileEntity entity = new MedicalLearnerProfileEntity();
        entity.setId(profile.id());
        entity.setUserId(profile.userId());
        entity.setClinicalTrainingStage(profile.clinicalTrainingStage().code());
        entity.setPrimaryDepartmentCode(profile.primaryMedicalDepartment().code());
        return entity;
    }
}
