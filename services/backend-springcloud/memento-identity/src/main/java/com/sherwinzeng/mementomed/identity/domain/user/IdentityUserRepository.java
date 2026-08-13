package com.sherwinzeng.mementomed.identity.domain.user;

import java.util.Optional;

/**
 * Repository port for local Memento Med identity users.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface IdentityUserRepository {
    /**
     * Finds one local user by identifier.
     *
     * @param userId local user identifier
     * @return local user when found
     */
    Optional<IdentityUser> findById(Long userId);

    /**
     * Finds one local user by public identifier.
     *
     * @param publicUserId non-sequential identifier exposed to clients
     * @return local user when found
     */
    Optional<IdentityUser> findByPublicUserId(String publicUserId);

    /**
     * Persists a local identity user.
     *
     * @param user local identity user
     * @return saved local identity user
     */
    IdentityUser save(IdentityUser user);
}
