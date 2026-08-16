package com.sherwinzeng.mementomed.identity.domain.avatar;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Repository contract for identity-owned avatar assets.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface IdentityAvatarAssetRepository {
    /**
     * Finds an avatar asset by its stable business identifier.
     *
     * @param assetId avatar asset identifier
     * @return matching asset when present
     */
    Optional<IdentityAvatarAsset> findByAssetId(String assetId);

    /**
     * Finds the currently active managed avatar for one user.
     *
     * @param userId local identity user identifier
     * @return active avatar when present
     */
    Optional<IdentityAvatarAsset> findActiveByUserId(Long userId);

    /**
     * Finds pending uploads whose processing lease has expired.
     *
     * @param staleBefore oldest live upload time
     * @param limit maximum assets to recover
     * @return stale pending avatar assets
     */
    List<IdentityAvatarAsset> findPendingBefore(Instant staleBefore, int limit);

    /**
     * Persists an avatar aggregate with optimistic locking.
     *
     * @param avatarAsset avatar aggregate
     * @return persisted aggregate
     */
    IdentityAvatarAsset save(IdentityAvatarAsset avatarAsset);
}
