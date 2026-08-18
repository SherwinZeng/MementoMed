package com.sherwinzeng.mementomed.education.infrastructure.persistence.vocabulary;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.LinkedHashMap;
import java.util.Map;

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
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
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
    public List<MedicalTerm> findByIds(List<Long> termIds) {
        Objects.requireNonNull(termIds, "termIds must not be null");
        if (termIds.isEmpty()) {
            return List.of();
        }
        List<Long> distinctIds = termIds.stream().filter(Objects::nonNull).distinct().toList();
        if (distinctIds.isEmpty()) {
            return List.of();
        }
        Map<Long, MedicalTerm> termsById = new LinkedHashMap<>();
        termMapper.selectByIds(distinctIds).stream()
                .map(MedicalTermPersistenceConverter::toDomain)
                .forEach(term -> termsById.put(term.contextId(), term));
        return termIds.stream().map(termsById::get).filter(Objects::nonNull).toList();
    }

    @Override
    public List<MedicalTerm> findPreferredByTermIds(
            List<Long> termIds,
            List<MedicalDepartment> preferredDepartments
    ) {
        Objects.requireNonNull(termIds, "termIds must not be null");
        Objects.requireNonNull(preferredDepartments, "preferredDepartments must not be null");
        List<Long> distinctTermIds = termIds.stream().filter(Objects::nonNull).distinct().toList();
        if (distinctTermIds.isEmpty()) {
            return List.of();
        }

        Map<Long, MedicalTerm> selected = new LinkedHashMap<>();
        List<String> departmentCodes = preferredDepartments.stream()
                .map(MedicalDepartment::code)
                .distinct()
                .toList();
        if (!departmentCodes.isEmpty()) {
            selectContexts(distinctTermIds, departmentCodes)
                    .forEach(term -> selected.putIfAbsent(term.termId(), term));
        }
        List<Long> missingTermIds = distinctTermIds.stream()
                .filter(termId -> !selected.containsKey(termId))
                .toList();
        if (!missingTermIds.isEmpty()) {
            selectContexts(missingTermIds, List.of())
                    .forEach(term -> selected.putIfAbsent(term.termId(), term));
        }
        return termIds.stream().map(selected::get).filter(Objects::nonNull).toList();
    }

    @Override
    public List<MedicalTerm> findEnabledByDepartment(MedicalDepartment department) {
        Objects.requireNonNull(department, "department must not be null");

        LambdaQueryWrapper<MedicalTermEntity> queryWrapper = new LambdaQueryWrapper<MedicalTermEntity>()
                .eq(MedicalTermEntity::getDepartmentCode, department.code())
                .eq(MedicalTermEntity::getEnabled, Boolean.TRUE)
                .orderByAsc(MedicalTermEntity::getId);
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
                .orderByAsc(MedicalTermEntity::getId)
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
        MedicalTermEntity existingEntity = termMapper.selectById(term.contextId());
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

    private List<MedicalTerm> selectContexts(List<Long> termIds, List<String> departmentCodes) {
        LambdaQueryWrapper<MedicalTermEntity> query = new LambdaQueryWrapper<MedicalTermEntity>()
                .in(MedicalTermEntity::getTermId, termIds)
                .eq(MedicalTermEntity::getEnabled, Boolean.TRUE)
                .orderByAsc(MedicalTermEntity::getId);
        if (!departmentCodes.isEmpty()) {
            query.in(MedicalTermEntity::getDepartmentCode, departmentCodes);
        }
        return termMapper.selectList(query).stream()
                .map(MedicalTermPersistenceConverter::toDomain)
                .toList();
    }
}
