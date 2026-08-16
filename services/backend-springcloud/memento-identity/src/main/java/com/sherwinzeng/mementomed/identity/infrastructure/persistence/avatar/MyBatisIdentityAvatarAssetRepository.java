package com.sherwinzeng.mementomed.identity.infrastructure.persistence.avatar;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sherwinzeng.mementomed.identity.domain.avatar.IdentityAvatarAsset;
import com.sherwinzeng.mementomed.identity.domain.avatar.IdentityAvatarAssetRepository;
import com.sherwinzeng.mementomed.identity.domain.avatar.IdentityAvatarAssetStatus;

/**
 * MyBatis-Plus repository for identity avatar assets.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Repository
public class MyBatisIdentityAvatarAssetRepository implements IdentityAvatarAssetRepository {
    private final IdentityAvatarAssetMapper avatarAssetMapper;

    @Autowired
    public MyBatisIdentityAvatarAssetRepository(IdentityAvatarAssetMapper avatarAssetMapper) {
        this.avatarAssetMapper = Objects.requireNonNull(avatarAssetMapper, "avatarAssetMapper must not be null");
    }

    @Override
    public Optional<IdentityAvatarAsset> findByAssetId(String assetId) {
        Objects.requireNonNull(assetId, "assetId must not be null");
        LambdaQueryWrapper<IdentityAvatarAssetEntity> query = new LambdaQueryWrapper<IdentityAvatarAssetEntity>()
                .eq(IdentityAvatarAssetEntity::getAssetId, assetId.trim());
        return Optional.ofNullable(avatarAssetMapper.selectOne(query))
                .map(IdentityAvatarAssetPersistenceConverter::toDomain);
    }

    @Override
    public Optional<IdentityAvatarAsset> findActiveByUserId(Long userId) {
        Objects.requireNonNull(userId, "userId must not be null");
        LambdaQueryWrapper<IdentityAvatarAssetEntity> query = new LambdaQueryWrapper<IdentityAvatarAssetEntity>()
                .eq(IdentityAvatarAssetEntity::getUserId, userId)
                .eq(IdentityAvatarAssetEntity::getAssetStatus, IdentityAvatarAssetStatus.ACTIVE.name())
                .eq(IdentityAvatarAssetEntity::getActiveMarker, 1);
        return Optional.ofNullable(avatarAssetMapper.selectOne(query))
                .map(IdentityAvatarAssetPersistenceConverter::toDomain);
    }

    @Override
    public List<IdentityAvatarAsset> findPendingBefore(Instant staleBefore, int limit) {
        Objects.requireNonNull(staleBefore, "staleBefore must not be null");
        LambdaQueryWrapper<IdentityAvatarAssetEntity> query = new LambdaQueryWrapper<IdentityAvatarAssetEntity>()
                .eq(IdentityAvatarAssetEntity::getAssetStatus, IdentityAvatarAssetStatus.PENDING_UPLOAD.name())
                .le(IdentityAvatarAssetEntity::getUpdatedAt, staleBefore)
                .orderByAsc(IdentityAvatarAssetEntity::getCreatedAt)
                .last("LIMIT " + Math.max(1, limit));
        return avatarAssetMapper.selectList(query).stream()
                .map(IdentityAvatarAssetPersistenceConverter::toDomain)
                .toList();
    }

    @Override
    public IdentityAvatarAsset save(IdentityAvatarAsset avatarAsset) {
        Objects.requireNonNull(avatarAsset, "avatarAsset must not be null");
        IdentityAvatarAssetEntity entity = IdentityAvatarAssetPersistenceConverter.toEntity(avatarAsset);
        if (entity.getId() == null) {
            avatarAssetMapper.insert(entity);
            return IdentityAvatarAssetPersistenceConverter.toDomain(entity);
        }
        int updatedRows = avatarAssetMapper.updateLifecycle(entity);
        if (updatedRows != 1) {
            throw new OptimisticLockingFailureException(
                    "Identity avatar asset was concurrently modified: " + avatarAsset.assetId()
            );
        }
        entity.setVersion(entity.getVersion() + 1);
        return IdentityAvatarAssetPersistenceConverter.toDomain(entity);
    }
}
