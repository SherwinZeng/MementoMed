package com.sherwinzeng.mementomed.identity.infrastructure.persistence.auth;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialAccount;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialAccountRepository;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginProvider;

/**
 * MyBatis-Plus implementation of third-party social account persistence.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Repository
public class MyBatisSocialAccountRepository implements SocialAccountRepository {
    private final SocialAccountMapper socialAccountMapper;

    @Autowired
    public MyBatisSocialAccountRepository(SocialAccountMapper socialAccountMapper) {
        this.socialAccountMapper = Objects.requireNonNull(socialAccountMapper, "socialAccountMapper must not be null");
    }

    /**
     * Finds one social account binding by protected provider identity hash.
     *
     * @param provider social login provider
     * @param providerUserIdHash deterministic provider user identifier hash
     * @param sandbox whether the provider identity came from sandbox
     * @return social account binding when found
     */
    @Override
    public Optional<SocialAccount> findByProviderIdentityHash(
            SocialLoginProvider provider,
            String providerUserIdHash,
            boolean sandbox
    ) {
        Objects.requireNonNull(provider, "provider must not be null");
        Objects.requireNonNull(providerUserIdHash, "providerUserIdHash must not be null");
        LambdaQueryWrapper<SocialAccountEntity> queryWrapper = new LambdaQueryWrapper<SocialAccountEntity>()
                .eq(SocialAccountEntity::getProvider, provider.name())
                .eq(SocialAccountEntity::getProviderUserIdHash, providerUserIdHash.trim())
                .eq(SocialAccountEntity::getSandbox, sandbox);
        return Optional.ofNullable(socialAccountMapper.selectOne(queryWrapper))
                .map(SocialAccountPersistenceConverter::toDomain);
    }

    /**
     * Finds active social bindings for one provider environment.
     *
     * @param provider social login provider
     * @param sandbox whether the provider identity came from sandbox
     * @return active bindings in the selected provider environment
     */
    @Override
    public List<SocialAccount> findByProviderAndSandbox(
            SocialLoginProvider provider,
            boolean sandbox
    ) {
        Objects.requireNonNull(provider, "provider must not be null");
        LambdaQueryWrapper<SocialAccountEntity> queryWrapper = new LambdaQueryWrapper<SocialAccountEntity>()
                .eq(SocialAccountEntity::getProvider, provider.name())
                .eq(SocialAccountEntity::getSandbox, sandbox)
                .orderByAsc(SocialAccountEntity::getBoundAt);
        return socialAccountMapper.selectList(queryWrapper)
                .stream()
                .map(SocialAccountPersistenceConverter::toDomain)
                .toList();
    }

    /**
     * Finds active social account bindings owned by one local user.
     *
     * @param userId local Memento Med user identifier
     * @return social account bindings for the user
     */
    @Override
    public List<SocialAccount> findByUserId(Long userId) {
        Objects.requireNonNull(userId, "userId must not be null");
        LambdaQueryWrapper<SocialAccountEntity> queryWrapper = new LambdaQueryWrapper<SocialAccountEntity>()
                .eq(SocialAccountEntity::getUserId, userId)
                .orderByAsc(SocialAccountEntity::getBoundAt);
        return socialAccountMapper.selectList(queryWrapper)
                .stream()
                .map(SocialAccountPersistenceConverter::toDomain)
                .toList();
    }

    /**
     * Finds the active binding for one user and social provider.
     *
     * @param userId local Memento Med user identifier
     * @param provider social login provider
     * @return active provider binding when found
     */
    @Override
    public Optional<SocialAccount> findByUserIdAndProvider(Long userId, SocialLoginProvider provider) {
        Objects.requireNonNull(userId, "userId must not be null");
        Objects.requireNonNull(provider, "provider must not be null");
        LambdaQueryWrapper<SocialAccountEntity> queryWrapper = new LambdaQueryWrapper<SocialAccountEntity>()
                .eq(SocialAccountEntity::getUserId, userId)
                .eq(SocialAccountEntity::getProvider, provider.name())
                .orderByDesc(SocialAccountEntity::getBoundAt)
                .last("LIMIT 1");
        return Optional.ofNullable(socialAccountMapper.selectOne(queryWrapper))
                .map(SocialAccountPersistenceConverter::toDomain);
    }

    /**
     * Persists one social account binding.
     *
     * @param socialAccount social account binding
     * @return saved social account binding
     */
    @Override
    public SocialAccount save(SocialAccount socialAccount) {
        Objects.requireNonNull(socialAccount, "socialAccount must not be null");
        SocialAccountEntity entity = SocialAccountPersistenceConverter.toEntity(socialAccount);
        Instant now = Instant.now();
        entity.setUpdatedAt(now);
        if (entity.getId() == null) {
            entity.setCreatedAt(now);
            socialAccountMapper.insert(entity);
            return SocialAccountPersistenceConverter.toDomain(entity);
        }
        SocialAccountEntity existingEntity = socialAccountMapper.selectById(entity.getId());
        entity.setCreatedAt(existingEntity == null ? now : existingEntity.getCreatedAt());
        socialAccountMapper.updateById(entity);
        return SocialAccountPersistenceConverter.toDomain(entity);
    }

    /**
     * Logically deactivates an obsolete social account binding.
     *
     * @param socialAccountId binding identifier
     */
    @Override
    public void deactivate(Long socialAccountId) {
        Objects.requireNonNull(socialAccountId, "socialAccountId must not be null");
        socialAccountMapper.deleteById(socialAccountId);
    }
}
