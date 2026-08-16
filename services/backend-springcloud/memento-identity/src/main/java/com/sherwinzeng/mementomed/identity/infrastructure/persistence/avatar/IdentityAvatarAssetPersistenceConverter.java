package com.sherwinzeng.mementomed.identity.infrastructure.persistence.avatar;

import com.sherwinzeng.mementomed.identity.domain.avatar.IdentityAvatarAsset;
import com.sherwinzeng.mementomed.identity.domain.avatar.IdentityAvatarAssetStatus;

/**
 * Converts identity avatar assets between domain and persistence models.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
final class IdentityAvatarAssetPersistenceConverter {
    private IdentityAvatarAssetPersistenceConverter() {
    }

    static IdentityAvatarAsset toDomain(IdentityAvatarAssetEntity entity) {
        return new IdentityAvatarAsset(
                entity.getId(),
                entity.getAssetId(),
                entity.getUserId(),
                entity.getObjectKey(),
                entity.getPublicUrl(),
                entity.getContentType(),
                entity.getContentLength(),
                IdentityAvatarAssetStatus.valueOf(entity.getAssetStatus()),
                entity.getFailureReason(),
                entity.getVersion(),
                entity.getActivatedAt(),
                entity.getRetirementRequestedAt(),
                entity.getRetiredAt(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    static IdentityAvatarAssetEntity toEntity(IdentityAvatarAsset asset) {
        IdentityAvatarAssetEntity entity = new IdentityAvatarAssetEntity();
        entity.setId(asset.id());
        entity.setAssetId(asset.assetId());
        entity.setUserId(asset.userId());
        entity.setObjectKey(asset.objectKey());
        entity.setPublicUrl(asset.publicUrl());
        entity.setContentType(asset.contentType());
        entity.setContentLength(asset.contentLength());
        entity.setAssetStatus(asset.status().name());
        entity.setActiveMarker(asset.status() == IdentityAvatarAssetStatus.ACTIVE ? 1 : null);
        entity.setFailureReason(asset.failureReason());
        entity.setVersion(asset.version());
        entity.setActivatedAt(asset.activatedAt());
        entity.setRetirementRequestedAt(asset.retirementRequestedAt());
        entity.setRetiredAt(asset.retiredAt());
        entity.setCreatedAt(asset.createdAt());
        entity.setUpdatedAt(asset.updatedAt());
        return entity;
    }
}
