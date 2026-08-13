package com.sherwinzeng.mementomed.identity.infrastructure.persistence.auth;

import java.time.Instant;
import java.util.Objects;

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
}
