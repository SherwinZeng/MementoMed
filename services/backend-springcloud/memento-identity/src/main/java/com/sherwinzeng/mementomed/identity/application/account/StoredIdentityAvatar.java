package com.sherwinzeng.mementomed.identity.application.account;

import java.util.Objects;

/**
 * Durable OSS location returned after an identity avatar upload.
 *
 * @param objectKey private storage key owned by the identity service
 * @param publicUrl public avatar URL persisted for clients
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record StoredIdentityAvatar(String objectKey, String publicUrl) {
    /**
     * Validates the durable object location.
     */
    public StoredIdentityAvatar {
        Objects.requireNonNull(objectKey, "objectKey must not be null");
        Objects.requireNonNull(publicUrl, "publicUrl must not be null");
        objectKey = objectKey.trim();
        publicUrl = publicUrl.trim();
        if (objectKey.isBlank() || publicUrl.isBlank()) {
            throw new IllegalArgumentException("Stored avatar location must not be blank");
        }
    }
}
