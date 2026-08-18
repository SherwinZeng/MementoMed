package com.sherwinzeng.mementomed.education.application.plan;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import com.sherwinzeng.mementomed.education.domain.plan.LearnerStudyPlan;
import com.sherwinzeng.mementomed.education.domain.plan.StudyPlanDepartment;

/**
 * Learner-facing representation of the current long-term study plan.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record StudyPlanView(
        Long learnerId,
        String memoryAlgorithmCode,
        int dailyNewWordTarget,
        String timeZone,
        long version,
        List<DepartmentPreferenceView> departments,
        Instant createdAt,
        Instant updatedAt
) {
    public static StudyPlanView from(LearnerStudyPlan plan) {
        return new StudyPlanView(
                plan.learnerId(),
                plan.memoryAlgorithm().code(),
                plan.dailyNewWordTarget(),
                plan.timeZone().getId(),
                plan.version(),
                plan.departments().stream().map(DepartmentPreferenceView::from).toList(),
                plan.createdAt(),
                plan.updatedAt()
        );
    }

    public record DepartmentPreferenceView(
            String departmentCode,
            BigDecimal preferenceWeight,
            boolean primaryDepartment
    ) {
        private static DepartmentPreferenceView from(StudyPlanDepartment department) {
            return new DepartmentPreferenceView(
                    department.department().code(),
                    department.preferenceWeight(),
                    department.primaryDepartment()
            );
        }
    }
}
