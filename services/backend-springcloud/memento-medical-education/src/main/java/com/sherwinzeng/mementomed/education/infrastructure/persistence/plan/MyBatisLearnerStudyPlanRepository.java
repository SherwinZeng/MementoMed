package com.sherwinzeng.mementomed.education.infrastructure.persistence.plan;

import java.time.ZoneId;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sherwinzeng.mementomed.education.domain.memory.MemoryAlgorithmCode;
import com.sherwinzeng.mementomed.education.domain.plan.LearnerStudyPlan;
import com.sherwinzeng.mementomed.education.domain.plan.LearnerStudyPlanRepository;
import com.sherwinzeng.mementomed.education.domain.plan.StudyPlanDepartment;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalDepartment;

/**
 * MyBatis-Plus repository for learner study-plan aggregates.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Repository
public class MyBatisLearnerStudyPlanRepository implements LearnerStudyPlanRepository {
    private final LearnerStudyPlanMapper studyPlanMapper;
    private final StudyPlanDepartmentMapper departmentMapper;

    public MyBatisLearnerStudyPlanRepository(
            LearnerStudyPlanMapper studyPlanMapper,
            StudyPlanDepartmentMapper departmentMapper
    ) {
        this.studyPlanMapper = Objects.requireNonNull(studyPlanMapper, "studyPlanMapper must not be null");
        this.departmentMapper = Objects.requireNonNull(departmentMapper, "departmentMapper must not be null");
    }

    @Override
    public Optional<LearnerStudyPlan> findByLearnerId(Long learnerId) {
        Objects.requireNonNull(learnerId, "learnerId must not be null");
        return Optional.ofNullable(studyPlanMapper.selectById(learnerId)).map(this::toDomain);
    }

    @Override
    public Optional<LearnerStudyPlan> findByLearnerIdForUpdate(Long learnerId) {
        Objects.requireNonNull(learnerId, "learnerId must not be null");
        LambdaQueryWrapper<LearnerStudyPlanEntity> query = new LambdaQueryWrapper<LearnerStudyPlanEntity>()
                .eq(LearnerStudyPlanEntity::getLearnerId, learnerId)
                .last("FOR UPDATE");
        return Optional.ofNullable(studyPlanMapper.selectOne(query)).map(this::toDomain);
    }

    @Override
    public LearnerStudyPlan save(LearnerStudyPlan studyPlan) {
        Objects.requireNonNull(studyPlan, "studyPlan must not be null");
        LearnerStudyPlanEntity entity = toEntity(studyPlan);
        if (studyPlanMapper.selectById(studyPlan.learnerId()) == null) {
            studyPlanMapper.insert(entity);
        } else {
            studyPlanMapper.updateById(entity);
        }

        LambdaQueryWrapper<StudyPlanDepartmentEntity> deleteQuery =
                new LambdaQueryWrapper<StudyPlanDepartmentEntity>()
                        .eq(StudyPlanDepartmentEntity::getLearnerId, studyPlan.learnerId());
        departmentMapper.delete(deleteQuery);
        for (StudyPlanDepartment department : studyPlan.departments()) {
            departmentMapper.insert(toEntity(studyPlan.learnerId(), department));
        }
        return studyPlan;
    }

    private LearnerStudyPlan toDomain(LearnerStudyPlanEntity entity) {
        List<StudyPlanDepartment> departments = departmentMapper.selectList(
                        new LambdaQueryWrapper<StudyPlanDepartmentEntity>()
                                .eq(StudyPlanDepartmentEntity::getLearnerId, entity.getLearnerId())
                                .orderByDesc(StudyPlanDepartmentEntity::getPrimaryDepartment)
                                .orderByAsc(StudyPlanDepartmentEntity::getDepartmentCode)
                ).stream()
                .map(row -> new StudyPlanDepartment(
                        MedicalDepartment.fromCode(row.getDepartmentCode()),
                        row.getPreferenceWeight(),
                        Boolean.TRUE.equals(row.getPrimaryDepartment())
                ))
                .toList();
        return LearnerStudyPlan.rehydrate(
                entity.getLearnerId(),
                MemoryAlgorithmCode.fromCode(entity.getMemoryAlgorithmCode()),
                entity.getDailyNewWordTarget(),
                ZoneId.of(entity.getTimeZone()),
                departments,
                entity.getPlanVersion(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    private LearnerStudyPlanEntity toEntity(LearnerStudyPlan plan) {
        LearnerStudyPlanEntity entity = new LearnerStudyPlanEntity();
        entity.setLearnerId(plan.learnerId());
        entity.setMemoryAlgorithmCode(plan.memoryAlgorithm().code());
        entity.setDailyNewWordTarget(plan.dailyNewWordTarget());
        entity.setTimeZone(plan.timeZone().getId());
        entity.setPlanVersion(plan.version());
        entity.setCreatedAt(plan.createdAt());
        entity.setUpdatedAt(plan.updatedAt());
        return entity;
    }

    private StudyPlanDepartmentEntity toEntity(Long learnerId, StudyPlanDepartment department) {
        StudyPlanDepartmentEntity entity = new StudyPlanDepartmentEntity();
        entity.setLearnerId(learnerId);
        entity.setDepartmentCode(department.department().code());
        entity.setPreferenceWeight(department.preferenceWeight());
        entity.setPrimaryDepartment(department.primaryDepartment());
        return entity;
    }
}
