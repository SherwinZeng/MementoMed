package com.sherwinzeng.mementomed.identity.domain.phone;

import java.util.Optional;

/**
 * Repository contract for verified phone login credentials.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface PhoneCredentialRepository {
    /**
     * Finds one phone credential by protected phone number hash.
     *
     * @param phoneNumberHash deterministic phone number hash
     * @return phone credential when found
     */
    Optional<PhoneCredential> findByPhoneNumberHash(String phoneNumberHash);

    /**
     * Finds the verified phone credential owned by one local user.
     *
     * @param userId local Memento Med user identifier
     * @return verified phone credential when found
     */
    Optional<PhoneCredential> findByUserId(Long userId);

    /**
     * Checks whether one local user has a verified phone credential.
     *
     * @param userId local Memento Med user identifier
     * @return true when the user has a verified phone credential
     */
    boolean existsByUserId(Long userId);

    /**
     * Persists one phone credential.
     *
     * @param phoneCredential phone credential to save
     * @return saved phone credential
     */
    PhoneCredential save(PhoneCredential phoneCredential);
}
