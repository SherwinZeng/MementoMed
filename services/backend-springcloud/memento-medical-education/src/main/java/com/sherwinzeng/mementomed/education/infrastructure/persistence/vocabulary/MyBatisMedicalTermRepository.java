package com.sherwinzeng.mementomed.education.infrastructure.persistence.vocabulary;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalDepartment;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalTerm;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalTermRepository;

/**
 * MyBatis-Plus implementation of medical English vocabulary persistence.
 *
 * <p>The repository keeps vocabulary storage concerns in infrastructure while exposing only the
 * domain repository contract to application services and domain workflows.</p>
 *
 * @author sherwinzeng <zengxiangruiit@gmail.com>
 */
@Repository
public class MyBatisMedicalTermRepository implements MedicalTermRepository {
    private final MedicalTermMapper termMapper;

    @Autowired
    public MyBatisMedicalTermRepository(MedicalTermMapper termMapper) {
        this.termMapper = Objects.requireNonNull(termMapper, "termMapper must not be null");
    }

    @Override
    public Optional<MedicalTerm> findById(Long termId) {
        Objects.requireNonNull(termId, "termId must not be null");
        return Optional.ofNullable(termMapper.selectById(termId))
                .map(MedicalTermPersistenceConverter::toDomain);
    }

    @Override
    public List<MedicalTerm> findEnabledByDepartment(MedicalDepartment department) {
        Objects.requireNonNull(department, "department must not be null");

        LambdaQueryWrapper<MedicalTermEntity> queryWrapper = new LambdaQueryWrapper<MedicalTermEntity>()
                .eq(MedicalTermEntity::getDepartmentCode, department.code())
                .eq(MedicalTermEntity::getEnabled, Boolean.TRUE)
                .orderByAsc(MedicalTermEntity::getDifficultyCode)
                .orderByAsc(MedicalTermEntity::getEnglishTerm);
        return termMapper.selectList(queryWrapper)
                .stream()
                .map(MedicalTermPersistenceConverter::toDomain)
                .toList();
    }

    @Override
    public List<MedicalTerm> findEnabledByDepartment(MedicalDepartment department, int offset, int limit) {
        Objects.requireNonNull(department, "department must not be null");
        if (offset < 0) {
            throw new IllegalArgumentException("offset must not be negative");
        }
        if (limit <= 0) {
            throw new IllegalArgumentException("limit must be positive");
        }

        LambdaQueryWrapper<MedicalTermEntity> queryWrapper = new LambdaQueryWrapper<MedicalTermEntity>()
                .eq(MedicalTermEntity::getDepartmentCode, department.code())
                .eq(MedicalTermEntity::getEnabled, Boolean.TRUE)
                .orderByAsc(MedicalTermEntity::getDifficultyCode)
                .orderByAsc(MedicalTermEntity::getEnglishTerm)
                .last("LIMIT " + limit + " OFFSET " + offset);
        return termMapper.selectList(queryWrapper)
                .stream()
                .map(MedicalTermPersistenceConverter::toDomain)
                .toList();
    }

    @Override
    public MedicalTerm save(MedicalTerm term) {
        Objects.requireNonNull(term, "term must not be null");

        MedicalTermEntity entity = MedicalTermPersistenceConverter.toEntity(term);
        MedicalTermEntity existingEntity = termMapper.selectById(term.termId());
        Instant now = Instant.now();

        if (existingEntity == null) {
            entity.setCreatedAt(now);
            entity.setUpdatedAt(now);
            termMapper.insert(entity);
            return term;
        }

        entity.setCreatedAt(existingEntity.getCreatedAt());
        entity.setUpdatedAt(now);
        termMapper.updateById(entity);
        return term;
    }
}
