package com.sherwinzeng.mementomed.identity.infrastructure.persistence.auth;

import com.sherwinzeng.mementomed.identity.domain.auth.IdentityClientType;
import com.sherwinzeng.mementomed.identity.domain.auth.RefreshTokenSession;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginProvider;

/**
 * Converts refresh token sessions between domain and persistence models.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
final class RefreshTokenPersistenceConverter {
    private RefreshTokenPersistenceConverter() {
    }

    /**
     * Converts a persistence entity into a domain refresh token session.
     *
     * @param entity persistence entity
     * @return domain refresh token session
     */
    static RefreshTokenSession toDomain(RefreshTokenEntity entity) {
        return new RefreshTokenSession(
                entity.getId(),
                entity.getUserId(),
                entity.getTokenId(),
                entity.getTokenFamilyId(),
                entity.getTokenHash(),
                SocialLoginProvider.valueOf(entity.getLoginProvider()),
                Boolean.TRUE.equals(entity.getSandbox()),
                IdentityClientType.valueOf(entity.getClientType()),
                entity.getDeviceId(),
                entity.getDeviceName(),
                entity.getIssuedAt(),
                entity.getExpiresAt(),
                entity.getLastUsedAt(),
                entity.getRevokedAt(),
                entity.getRevokeReason(),
                entity.getReplacedByTokenId()
        );
    }

    /**
     * Converts a domain refresh token session into a persistence entity.
     *
     * @param refreshTokenSession domain refresh token session
     * @return persistence entity
     */
    static RefreshTokenEntity toEntity(RefreshTokenSession refreshTokenSession) {
        RefreshTokenEntity entity = new RefreshTokenEntity();
        entity.setId(refreshTokenSession.id());
        entity.setUserId(refreshTokenSession.userId());
        entity.setTokenId(refreshTokenSession.tokenId());
        entity.setTokenFamilyId(refreshTokenSession.tokenFamilyId());
        entity.setTokenHash(refreshTokenSession.tokenHash());
        entity.setLoginProvider(refreshTokenSession.loginProvider().name());
        entity.setSandbox(refreshTokenSession.sandbox());
        entity.setClientType(refreshTokenSession.clientType().name());
        entity.setDeviceId(refreshTokenSession.deviceId());
        entity.setDeviceName(refreshTokenSession.deviceName());
        entity.setIssuedAt(refreshTokenSession.issuedAt());
        entity.setExpiresAt(refreshTokenSession.expiresAt());
        entity.setLastUsedAt(refreshTokenSession.lastUsedAt());
        entity.setRevokedAt(refreshTokenSession.revokedAt());
        entity.setRevokeReason(refreshTokenSession.revokeReason());
        entity.setReplacedByTokenId(refreshTokenSession.replacedByTokenId());
        return entity;
    }
}
