package com.sherwinzeng.mementomed.identity.application.account;

/**
 * Result returned after a user avatar is stored and persisted.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param avatarUrl durable platform-managed avatar URL
 */
public record IdentityAvatarUploadResult(String avatarUrl) {
}
