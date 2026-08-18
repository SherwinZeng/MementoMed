package com.sherwinzeng.mementomed.education.interfaces.rest.plan;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;

import com.sherwinzeng.mementomed.education.application.plan.SaveStudyPlanCommand;

/**
 * REST request for creating or updating the authenticated learner's long-term study plan.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record SaveStudyPlanRequest(
        @Min(10) @Max(200) int dailyNewWordTarget,
        String timeZone,
        String memoryAlgorithmCode,
        @NotEmpty List<@Valid StudyPlanDepartmentRequest> departments
) {
    SaveStudyPlanCommand toCommand(Long learnerId) {
        return new SaveStudyPlanCommand(
                learnerId,
                dailyNewWordTarget,
                timeZone == null || timeZone.isBlank() ? "Asia/Shanghai" : timeZone.trim(),
                memoryAlgorithmCode == null || memoryAlgorithmCode.isBlank()
                        ? "fsrs"
                        : memoryAlgorithmCode.trim(),
                departments.stream().map(StudyPlanDepartmentRequest::toCommand).toList()
        );
    }
}
