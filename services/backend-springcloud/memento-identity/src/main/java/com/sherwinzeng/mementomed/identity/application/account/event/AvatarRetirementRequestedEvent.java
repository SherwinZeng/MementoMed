package com.sherwinzeng.mementomed.identity.application.account.event;

import java.time.Instant;
import java.util.Objects;

/**
 * Event payload requesting retirement of a superseded identity avatar object.
 *
 * @param avatarAssetId stable avatar asset identifier
 * @param publicUserId non-sequential identity user identifier
 * @param requestedAt time when the avatar was superseded
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record AvatarRetirementRequestedEvent(
        String avatarAssetId,
        String publicUserId,
        Instant requestedAt
) {
    /**
     * Validates the retirement event payload.
     */
    public AvatarRetirementRequestedEvent {
        Objects.requireNonNull(avatarAssetId, "avatarAssetId must not be null");
        Objects.requireNonNull(publicUserId, "publicUserId must not be null");
        Objects.requireNonNull(requestedAt, "requestedAt must not be null");
        avatarAssetId = avatarAssetId.trim();
        publicUserId = publicUserId.trim();
        if (avatarAssetId.isBlank() || publicUserId.isBlank()) {
            throw new IllegalArgumentException("Avatar retirement identifiers must not be blank");
        }
    }
}
