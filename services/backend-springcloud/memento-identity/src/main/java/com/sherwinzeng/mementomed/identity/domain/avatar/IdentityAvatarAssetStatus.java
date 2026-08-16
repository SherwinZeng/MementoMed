package com.sherwinzeng.mementomed.identity.domain.avatar;

/**
 * Lifecycle states for a user-managed identity avatar asset.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public enum IdentityAvatarAssetStatus {
    PENDING_UPLOAD,
    ACTIVE,
    UPLOAD_FAILED,
    RETIREMENT_PENDING,
    RETIRED,
    RETIREMENT_FAILED
}
