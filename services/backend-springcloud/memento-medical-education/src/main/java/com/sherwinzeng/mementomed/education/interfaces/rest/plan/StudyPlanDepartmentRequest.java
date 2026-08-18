package com.sherwinzeng.mementomed.education.interfaces.rest.plan;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;

import com.sherwinzeng.mementomed.education.application.plan.StudyPlanDepartmentCommand;

/**
 * REST input for one department preference in a learner study plan.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record StudyPlanDepartmentRequest(
        @NotBlank String departmentCode,
        @DecimalMin(value = "0.0", inclusive = false)
        @DecimalMax("10.0") BigDecimal preferenceWeight,
        boolean primaryDepartment
) {
    StudyPlanDepartmentCommand toCommand() {
        return new StudyPlanDepartmentCommand(departmentCode, preferenceWeight, primaryDepartment);
    }
}
