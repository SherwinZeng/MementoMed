package com.sherwinzeng.mementomed.identity.infrastructure.persistence.auth;

import com.sherwinzeng.mementomed.identity.domain.auth.SocialAccount;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginProvider;

/**
 * Converts social account bindings between domain and persistence models.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
final class SocialAccountPersistenceConverter {
    private SocialAccountPersistenceConverter() {
    }

    /**
     * Converts a persistence entity into a domain social account.
     *
     * @param entity persistence entity
     * @return domain social account
     */
    static SocialAccount toDomain(SocialAccountEntity entity) {
        return new SocialAccount(
                entity.getId(),
                entity.getUserId(),
                SocialLoginProvider.valueOf(entity.getProvider()),
                entity.getProviderUserIdHash(),
                entity.getProviderUserIdEncrypted(),
                entity.getProviderOpenId(),
                entity.getProviderUnionId(),
                entity.getProviderDisplayName(),
                entity.getProviderAvatarUrl(),
                Boolean.TRUE.equals(entity.getSandbox()),
                entity.getBoundAt(),
                entity.getLastLoginAt()
        );
    }

    /**
     * Converts a domain social account into a persistence entity.
     *
     * @param socialAccount domain social account
     * @return persistence entity
     */
    static SocialAccountEntity toEntity(SocialAccount socialAccount) {
        SocialAccountEntity entity = new SocialAccountEntity();
        entity.setId(socialAccount.id());
        entity.setUserId(socialAccount.userId());
        entity.setProvider(socialAccount.provider().name());
        entity.setProviderUserIdHash(socialAccount.providerUserIdHash());
        entity.setProviderUserIdEncrypted(socialAccount.providerUserIdEncrypted());
        entity.setProviderOpenId(socialAccount.providerOpenId());
        entity.setProviderUnionId(socialAccount.providerUnionId());
        entity.setProviderDisplayName(socialAccount.providerDisplayName());
        entity.setProviderAvatarUrl(socialAccount.providerAvatarUrl());
        entity.setSandbox(socialAccount.sandbox());
        entity.setBoundAt(socialAccount.boundAt());
        entity.setLastLoginAt(socialAccount.lastLoginAt());
        return entity;
    }
}
