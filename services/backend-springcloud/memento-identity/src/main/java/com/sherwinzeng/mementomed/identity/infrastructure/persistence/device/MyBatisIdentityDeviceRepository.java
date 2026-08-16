package com.sherwinzeng.mementomed.identity.infrastructure.persistence.device;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.sherwinzeng.mementomed.identity.domain.device.IdentityDevice;
import com.sherwinzeng.mementomed.identity.domain.device.IdentityDeviceRepository;

/**
 * MyBatis-Plus repository for identity device aggregates.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Repository
public class MyBatisIdentityDeviceRepository implements IdentityDeviceRepository {
    private final IdentityDeviceMapper mapper;

    @Autowired
    public MyBatisIdentityDeviceRepository(IdentityDeviceMapper mapper) {
        this.mapper = Objects.requireNonNull(mapper, "mapper must not be null");
    }

    @Override
    public IdentityDevice save(IdentityDevice device) {
        Objects.requireNonNull(device, "device must not be null");
        IdentityDeviceEntity entity = IdentityDevicePersistenceConverter.toEntity(device);
        Instant now = Instant.now();
        entity.setUpdatedAt(now);
        if (entity.getId() == null) {
            entity.setCreatedAt(now);
            mapper.insert(entity);
        } else if (mapper.updateById(entity) == 0) {
            throw new IllegalStateException("Identity device changed concurrently.");
        }
        return IdentityDevicePersistenceConverter.toDomain(entity);
    }

    @Override
    public Optional<IdentityDevice> findByUserIdAndInstallationIdHash(Long userId, String installationIdHash) {
        LambdaQueryWrapper<IdentityDeviceEntity> query = new LambdaQueryWrapper<IdentityDeviceEntity>()
                .eq(IdentityDeviceEntity::getUserId, userId)
                .eq(IdentityDeviceEntity::getInstallationIdHash, installationIdHash);
        return Optional.ofNullable(mapper.selectOne(query)).map(IdentityDevicePersistenceConverter::toDomain);
    }

    @Override
    public Optional<IdentityDevice> findByPublicDeviceId(String publicDeviceId) {
        LambdaQueryWrapper<IdentityDeviceEntity> query = new LambdaQueryWrapper<IdentityDeviceEntity>()
                .eq(IdentityDeviceEntity::getPublicDeviceId, publicDeviceId);
        return Optional.ofNullable(mapper.selectOne(query)).map(IdentityDevicePersistenceConverter::toDomain);
    }

    @Override
    public List<IdentityDevice> findByUserId(Long userId) {
        LambdaQueryWrapper<IdentityDeviceEntity> query = new LambdaQueryWrapper<IdentityDeviceEntity>()
                .eq(IdentityDeviceEntity::getUserId, userId)
                .orderByDesc(IdentityDeviceEntity::getLastActiveAt);
        return mapper.selectList(query).stream().map(IdentityDevicePersistenceConverter::toDomain).toList();
    }
}
