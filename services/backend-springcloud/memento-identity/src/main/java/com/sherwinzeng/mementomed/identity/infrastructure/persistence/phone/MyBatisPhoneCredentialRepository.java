package com.sherwinzeng.mementomed.identity.infrastructure.persistence.phone;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sherwinzeng.mementomed.identity.domain.phone.PhoneCredential;
import com.sherwinzeng.mementomed.identity.domain.phone.PhoneCredentialRepository;

/**
 * MyBatis-Plus implementation of verified phone credential persistence.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Repository
public class MyBatisPhoneCredentialRepository implements PhoneCredentialRepository {
    private final PhoneCredentialMapper phoneCredentialMapper;

    @Autowired
    public MyBatisPhoneCredentialRepository(PhoneCredentialMapper phoneCredentialMapper) {
        this.phoneCredentialMapper = Objects.requireNonNull(phoneCredentialMapper, "phoneCredentialMapper must not be null");
    }

    /**
     * Finds one phone credential by protected phone number hash.
     *
     * @param phoneNumberHash deterministic phone number hash
     * @return phone credential when found
     */
    @Override
    public Optional<PhoneCredential> findByPhoneNumberHash(String phoneNumberHash) {
        Objects.requireNonNull(phoneNumberHash, "phoneNumberHash must not be null");
        LambdaQueryWrapper<PhoneCredentialEntity> queryWrapper = new LambdaQueryWrapper<PhoneCredentialEntity>()
                .eq(PhoneCredentialEntity::getPhoneNumberHash, phoneNumberHash.trim())
                .eq(PhoneCredentialEntity::getVerified, true);
        return Optional.ofNullable(phoneCredentialMapper.selectOne(queryWrapper))
                .map(PhoneCredentialPersistenceConverter::toDomain);
    }

    /**
     * Finds the verified phone credential owned by one local user.
     *
     * @param userId local Memento Med user identifier
     * @return verified phone credential when found
     */
    @Override
    public Optional<PhoneCredential> findByUserId(Long userId) {
        Objects.requireNonNull(userId, "userId must not be null");
        LambdaQueryWrapper<PhoneCredentialEntity> queryWrapper = new LambdaQueryWrapper<PhoneCredentialEntity>()
                .eq(PhoneCredentialEntity::getUserId, userId)
                .eq(PhoneCredentialEntity::getVerified, true)
                .last("LIMIT 1");
        return Optional.ofNullable(phoneCredentialMapper.selectOne(queryWrapper))
                .map(PhoneCredentialPersistenceConverter::toDomain);
    }

    /**
     * Checks whether one local user has a verified phone credential.
     *
     * @param userId local Memento Med user identifier
     * @return true when the user has a verified phone credential
     */
    @Override
    public boolean existsByUserId(Long userId) {
        Objects.requireNonNull(userId, "userId must not be null");
        LambdaQueryWrapper<PhoneCredentialEntity> queryWrapper = new LambdaQueryWrapper<PhoneCredentialEntity>()
                .eq(PhoneCredentialEntity::getUserId, userId)
                .eq(PhoneCredentialEntity::getVerified, true)
                .last("LIMIT 1");
        return phoneCredentialMapper.selectCount(queryWrapper) > 0;
    }

    /**
     * Persists one phone credential.
     *
     * @param phoneCredential phone credential to save
     * @return saved phone credential
     */
    @Override
    public PhoneCredential save(PhoneCredential phoneCredential) {
        Objects.requireNonNull(phoneCredential, "phoneCredential must not be null");
        PhoneCredentialEntity entity = PhoneCredentialPersistenceConverter.toEntity(phoneCredential);
        Instant now = Instant.now();
        entity.setUpdatedAt(now);
        if (entity.getId() == null) {
            entity.setCreatedAt(now);
            phoneCredentialMapper.insert(entity);
            return PhoneCredentialPersistenceConverter.toDomain(entity);
        }
        PhoneCredentialEntity existingEntity = phoneCredentialMapper.selectById(entity.getId());
        entity.setCreatedAt(existingEntity == null ? now : existingEntity.getCreatedAt());
        phoneCredentialMapper.updateById(entity);
        return PhoneCredentialPersistenceConverter.toDomain(entity);
    }
}
