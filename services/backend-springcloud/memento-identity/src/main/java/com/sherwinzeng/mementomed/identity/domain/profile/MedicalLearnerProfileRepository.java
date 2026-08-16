package com.sherwinzeng.mementomed.identity.domain.profile;

import java.util.Optional;

/**
 * Repository port for account-level medical learner profiles.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface MedicalLearnerProfileRepository {
    /**
     * Finds the medical learner profile owned by one identity user.
     *
     * @param userId canonical identity user identifier
     * @return learner profile when the user has completed personal information
     */
    Optional<MedicalLearnerProfile> findByUserId(Long userId);

    /**
     * Persists a medical learner profile.
     *
     * @param profile medical learner profile
     * @return saved profile
     */
    MedicalLearnerProfile save(MedicalLearnerProfile profile);
}
