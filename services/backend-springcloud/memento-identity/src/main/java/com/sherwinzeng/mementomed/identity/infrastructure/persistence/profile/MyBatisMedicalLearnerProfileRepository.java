package com.sherwinzeng.mementomed.identity.infrastructure.persistence.profile;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sherwinzeng.mementomed.identity.domain.profile.MedicalLearnerProfile;
import com.sherwinzeng.mementomed.identity.domain.profile.MedicalLearnerProfileRepository;

/**
 * MyBatis-Plus repository for account-level medical learner profiles.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Repository
public class MyBatisMedicalLearnerProfileRepository implements MedicalLearnerProfileRepository {
    private final MedicalLearnerProfileMapper medicalLearnerProfileMapper;

    @Autowired
    public MyBatisMedicalLearnerProfileRepository(MedicalLearnerProfileMapper medicalLearnerProfileMapper) {
        this.medicalLearnerProfileMapper = Objects.requireNonNull(
                medicalLearnerProfileMapper,
                "medicalLearnerProfileMapper must not be null"
        );
    }

    @Override
    public Optional<MedicalLearnerProfile> findByUserId(Long userId) {
        Objects.requireNonNull(userId, "userId must not be null");
        LambdaQueryWrapper<MedicalLearnerProfileEntity> query =
                new LambdaQueryWrapper<MedicalLearnerProfileEntity>()
                        .eq(MedicalLearnerProfileEntity::getUserId, userId);
        return Optional.ofNullable(medicalLearnerProfileMapper.selectOne(query))
                .map(MedicalLearnerProfilePersistenceConverter::toDomain);
    }

    @Override
    public MedicalLearnerProfile save(MedicalLearnerProfile profile) {
        Objects.requireNonNull(profile, "profile must not be null");
        MedicalLearnerProfileEntity entity = MedicalLearnerProfilePersistenceConverter.toEntity(profile);
        Instant now = Instant.now();
        entity.setUpdatedAt(now);
        if (entity.getId() == null) {
            entity.setCreatedAt(now);
            medicalLearnerProfileMapper.insert(entity);
        } else {
            MedicalLearnerProfileEntity existing = medicalLearnerProfileMapper.selectById(entity.getId());
            entity.setCreatedAt(existing == null ? now : existing.getCreatedAt());
            medicalLearnerProfileMapper.updateById(entity);
        }
        return MedicalLearnerProfilePersistenceConverter.toDomain(entity);
    }
}
