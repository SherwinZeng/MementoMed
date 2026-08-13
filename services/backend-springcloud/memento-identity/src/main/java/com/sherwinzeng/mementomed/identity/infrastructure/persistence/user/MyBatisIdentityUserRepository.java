package com.sherwinzeng.mementomed.identity.infrastructure.persistence.user;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUser;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUserRepository;

/**
 * MyBatis-Plus implementation of local identity user persistence.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Repository
public class MyBatisIdentityUserRepository implements IdentityUserRepository {
    private final IdentityUserMapper identityUserMapper;

    @Autowired
    public MyBatisIdentityUserRepository(IdentityUserMapper identityUserMapper) {
        this.identityUserMapper = Objects.requireNonNull(identityUserMapper, "identityUserMapper must not be null");
    }

    /**
     * Finds one local user by identifier.
     *
     * @param userId local user identifier
     * @return local user when found
     */
    @Override
    public Optional<IdentityUser> findById(Long userId) {
        Objects.requireNonNull(userId, "userId must not be null");
        return Optional.ofNullable(identityUserMapper.selectById(userId))
                .map(IdentityUserPersistenceConverter::toDomain);
    }

    /**
     * Finds one local user by public identifier.
     *
     * @param publicUserId non-sequential identifier exposed to clients
     * @return local user when found
     */
    @Override
    public Optional<IdentityUser> findByPublicUserId(String publicUserId) {
        Objects.requireNonNull(publicUserId, "publicUserId must not be null");
        LambdaQueryWrapper<IdentityUserEntity> queryWrapper = new LambdaQueryWrapper<IdentityUserEntity>()
                .eq(IdentityUserEntity::getPublicUserId, publicUserId.trim());
        return Optional.ofNullable(identityUserMapper.selectOne(queryWrapper))
                .map(IdentityUserPersistenceConverter::toDomain);
    }

    /**
     * Persists a local identity user.
     *
     * @param user local identity user
     * @return saved local identity user
     */
    @Override
    public IdentityUser save(IdentityUser user) {
        Objects.requireNonNull(user, "user must not be null");
        IdentityUserEntity entity = IdentityUserPersistenceConverter.toEntity(user);
        Instant now = Instant.now();
        entity.setUpdatedAt(now);
        if (entity.getId() == null) {
            entity.setCreatedAt(now);
            identityUserMapper.insert(entity);
            return IdentityUserPersistenceConverter.toDomain(entity);
        }
        IdentityUserEntity existingEntity = identityUserMapper.selectById(entity.getId());
        entity.setCreatedAt(existingEntity == null ? now : existingEntity.getCreatedAt());
        identityUserMapper.updateById(entity);
        return IdentityUserPersistenceConverter.toDomain(entity);
    }
}
