package com.sherwinzeng.mementomed.identity.infrastructure.persistence.user;

import com.sherwinzeng.mementomed.identity.domain.user.IdentityAccountStatus;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUser;

/**
 * Converts local identity users between domain and persistence models.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
final class IdentityUserPersistenceConverter {
    private IdentityUserPersistenceConverter() {
    }

    /**
     * Converts a persistence entity into a domain user.
     *
     * @param entity persistence entity
     * @return domain user
     */
    static IdentityUser toDomain(IdentityUserEntity entity) {
        return new IdentityUser(
                entity.getId(),
                entity.getPublicUserId(),
                entity.getDisplayName(),
                entity.getAvatarUrl(),
                IdentityAccountStatus.valueOf(entity.getAccountStatus()),
                entity.getRegistrationProvider(),
                entity.getLastLoginAt()
        );
    }

    /**
     * Converts a domain user into a persistence entity.
     *
     * @param user domain user
     * @return persistence entity
     */
    static IdentityUserEntity toEntity(IdentityUser user) {
        IdentityUserEntity entity = new IdentityUserEntity();
        entity.setId(user.id());
        entity.setPublicUserId(user.publicUserId());
        entity.setDisplayName(user.displayName());
        entity.setAvatarUrl(user.avatarUrl());
        entity.setAccountStatus(user.accountStatus().name());
        entity.setRegistrationProvider(user.registrationProvider());
        entity.setLastLoginAt(user.lastLoginAt());
        return entity;
    }
}
