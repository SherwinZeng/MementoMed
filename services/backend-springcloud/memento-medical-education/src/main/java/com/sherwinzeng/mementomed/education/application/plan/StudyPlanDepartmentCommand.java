package com.sherwinzeng.mementomed.education.application.plan;

import java.math.BigDecimal;

import com.sherwinzeng.mementomed.education.domain.plan.StudyPlanDepartment;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalDepartment;

/**
 * Application input for one department preference in a learner study plan.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record StudyPlanDepartmentCommand(
        String departmentCode,
        BigDecimal preferenceWeight,
        boolean primaryDepartment
) {
    public StudyPlanDepartment toDomain() {
        return new StudyPlanDepartment(
                MedicalDepartment.fromCode(departmentCode),
                preferenceWeight == null ? BigDecimal.ONE : preferenceWeight,
                primaryDepartment
        );
    }
}
