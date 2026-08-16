package com.sherwinzeng.mementomed.identity.infrastructure.persistence.auth;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.sherwinzeng.mementomed.identity.domain.auth.RefreshTokenRepository;
import com.sherwinzeng.mementomed.identity.domain.auth.RefreshTokenSession;

/**
 * MyBatis-Plus implementation of refresh token session persistence.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Repository
public class MyBatisRefreshTokenRepository implements RefreshTokenRepository {
    private final RefreshTokenMapper refreshTokenMapper;

    @Autowired
    public MyBatisRefreshTokenRepository(RefreshTokenMapper refreshTokenMapper) {
        this.refreshTokenMapper = Objects.requireNonNull(refreshTokenMapper, "refreshTokenMapper must not be null");
    }

    /**
     * Persists one refresh token session.
     *
     * @param refreshTokenSession refresh token session
     * @return saved refresh token session
     */
    @Override
    public RefreshTokenSession save(RefreshTokenSession refreshTokenSession) {
        Objects.requireNonNull(refreshTokenSession, "refreshTokenSession must not be null");
        RefreshTokenEntity entity = RefreshTokenPersistenceConverter.toEntity(refreshTokenSession);
        Instant now = Instant.now();
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        refreshTokenMapper.insert(entity);
        return RefreshTokenPersistenceConverter.toDomain(entity);
    }

    /**
     * Finds one refresh token session by its SHA-256 hash.
     *
     * @param tokenHash SHA-256 hash of the raw refresh token
     * @return refresh token session when found
     */
    @Override
    public Optional<RefreshTokenSession> findByTokenHash(String tokenHash) {
        Objects.requireNonNull(tokenHash, "tokenHash must not be null");
        LambdaQueryWrapper<RefreshTokenEntity> queryWrapper = new LambdaQueryWrapper<RefreshTokenEntity>()
                .eq(RefreshTokenEntity::getTokenHash, tokenHash);
        return Optional.ofNullable(refreshTokenMapper.selectOne(queryWrapper))
                .map(RefreshTokenPersistenceConverter::toDomain);
    }

    /**
     * Atomically consumes one active refresh token during rotation.
     *
     * @param tokenHash SHA-256 hash of the token being consumed
     * @param replacementTokenId identifier of the newly issued refresh token
     * @param usedAt server time when rotation occurred
     * @return true when the token was active and consumed exactly once
     */
    @Override
    public boolean rotateActiveToken(String tokenHash, String replacementTokenId, Instant usedAt) {
        Objects.requireNonNull(tokenHash, "tokenHash must not be null");
        Objects.requireNonNull(replacementTokenId, "replacementTokenId must not be null");
        Objects.requireNonNull(usedAt, "usedAt must not be null");
        LambdaUpdateWrapper<RefreshTokenEntity> updateWrapper = new LambdaUpdateWrapper<RefreshTokenEntity>()
                .eq(RefreshTokenEntity::getTokenHash, tokenHash)
                .isNull(RefreshTokenEntity::getRevokedAt)
                .gt(RefreshTokenEntity::getExpiresAt, usedAt)
                .set(RefreshTokenEntity::getLastUsedAt, usedAt)
                .set(RefreshTokenEntity::getRevokedAt, usedAt)
                .set(RefreshTokenEntity::getRevokeReason, "ROTATED")
                .set(RefreshTokenEntity::getReplacedByTokenId, replacementTokenId)
                .set(RefreshTokenEntity::getUpdatedAt, usedAt);
        return refreshTokenMapper.update(null, updateWrapper) > 0;
    }

    /**
     * Revokes every active refresh token in one token family after replay detection.
     *
     * @param tokenFamilyId stable refresh token family identifier
     * @param revokeReason stable revocation reason
     * @return number of active tokens revoked
     */
    @Override
    public int revokeActiveTokenFamily(String tokenFamilyId, String revokeReason) {
        Objects.requireNonNull(tokenFamilyId, "tokenFamilyId must not be null");
        Objects.requireNonNull(revokeReason, "revokeReason must not be null");
        Instant now = Instant.now();
        LambdaUpdateWrapper<RefreshTokenEntity> updateWrapper = new LambdaUpdateWrapper<RefreshTokenEntity>()
                .eq(RefreshTokenEntity::getTokenFamilyId, tokenFamilyId)
                .isNull(RefreshTokenEntity::getRevokedAt)
                .set(RefreshTokenEntity::getRevokedAt, now)
                .set(RefreshTokenEntity::getRevokeReason, revokeReason)
                .set(RefreshTokenEntity::getUpdatedAt, now);
        return refreshTokenMapper.update(null, updateWrapper);
    }

    /**
     * Revokes an active refresh token by its SHA-256 hash.
     *
     * @param tokenHash SHA-256 hash of the raw refresh token
     * @param revokeReason stable revocation reason
     * @return true when an active refresh token was revoked
     */
    @Override
    public boolean revokeByTokenHash(String tokenHash, String revokeReason) {
        Objects.requireNonNull(tokenHash, "tokenHash must not be null");
        Objects.requireNonNull(revokeReason, "revokeReason must not be null");
        Instant now = Instant.now();
        LambdaUpdateWrapper<RefreshTokenEntity> updateWrapper = new LambdaUpdateWrapper<RefreshTokenEntity>()
                .eq(RefreshTokenEntity::getTokenHash, tokenHash)
                .isNull(RefreshTokenEntity::getRevokedAt)
                .gt(RefreshTokenEntity::getExpiresAt, now)
                .set(RefreshTokenEntity::getRevokedAt, now)
                .set(RefreshTokenEntity::getRevokeReason, revokeReason)
                .set(RefreshTokenEntity::getUpdatedAt, now);
        return refreshTokenMapper.update(null, updateWrapper) > 0;
    }

    /** Revokes every active refresh session owned by one account device. */
    @Override
    public int revokeActiveByUserIdAndDeviceId(Long userId, String deviceId, String revokeReason) {
        Objects.requireNonNull(userId, "userId must not be null");
        Objects.requireNonNull(deviceId, "deviceId must not be null");
        Objects.requireNonNull(revokeReason, "revokeReason must not be null");
        Instant now = Instant.now();
        LambdaUpdateWrapper<RefreshTokenEntity> updateWrapper = new LambdaUpdateWrapper<RefreshTokenEntity>()
                .eq(RefreshTokenEntity::getUserId, userId)
                .eq(RefreshTokenEntity::getDeviceId, deviceId)
                .isNull(RefreshTokenEntity::getRevokedAt)
                .set(RefreshTokenEntity::getRevokedAt, now)
                .set(RefreshTokenEntity::getRevokeReason, revokeReason)
                .set(RefreshTokenEntity::getUpdatedAt, now);
        return refreshTokenMapper.update(null, updateWrapper);
    }
}
