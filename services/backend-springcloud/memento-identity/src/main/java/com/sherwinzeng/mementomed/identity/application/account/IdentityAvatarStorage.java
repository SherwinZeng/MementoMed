package com.sherwinzeng.mementomed.identity.application.account;

/**
 * Application port for storing platform-managed identity avatars.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface IdentityAvatarStorage {
    /**
     * Indicates whether the backing object storage is fully configured.
     *
     * @return {@code true} when avatar uploads can be accepted
     */
    boolean isAvailable();

    /**
     * Allocates a deterministic identity-owned object key before upload begins.
     *
     * @param publicUserId public user identifier used as the ownership namespace
     * @param avatarAssetId stable avatar asset identifier
     * @param extension verified image extension
     * @return normalized object key
     */
    String allocateObjectKey(String publicUserId, String avatarAssetId, String extension);

    /**
     * Stores a validated avatar under the user's isolated object prefix.
     *
     * @param objectKey preallocated identity-owned object key
     * @param avatar validated avatar binary
     * @return durable object location
     */
    StoredIdentityAvatar store(String objectKey, IdentityAvatarBinary avatar);

    /**
     * Deletes a previously managed avatar object. Implementations must be idempotent.
     *
     * @param objectKey identity-owned object key
     */
    void delete(String objectKey);
}
