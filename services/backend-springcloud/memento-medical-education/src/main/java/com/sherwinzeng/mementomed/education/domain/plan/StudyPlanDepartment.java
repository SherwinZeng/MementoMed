package com.sherwinzeng.mementomed.education.domain.plan;

import java.math.BigDecimal;
import java.util.Objects;

import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalDepartment;

/**
 * One department preference inside a learner's long-term study plan.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param department selected medical department
 * @param preferenceWeight positive relative weight used for new-word allocation
 * @param primaryDepartment whether this is the learner's primary department
 */
public record StudyPlanDepartment(
        MedicalDepartment department,
        BigDecimal preferenceWeight,
        boolean primaryDepartment
) {
    private static final BigDecimal MAX_WEIGHT = BigDecimal.TEN;

    public StudyPlanDepartment {
        department = Objects.requireNonNull(department, "department must not be null");
        preferenceWeight = Objects.requireNonNull(preferenceWeight, "preferenceWeight must not be null")
                .stripTrailingZeros();
        if (preferenceWeight.compareTo(BigDecimal.ZERO) <= 0
                || preferenceWeight.compareTo(MAX_WEIGHT) > 0) {
            throw new IllegalArgumentException("preferenceWeight must be between 0 and 10");
        }
    }

    public static StudyPlanDepartment equallyWeighted(MedicalDepartment department, boolean primaryDepartment) {
        return new StudyPlanDepartment(department, BigDecimal.ONE, primaryDepartment);
    }
}
