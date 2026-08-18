package com.sherwinzeng.mementomed.education.application.plan;

import java.time.ZoneId;
import java.util.List;

import com.sherwinzeng.mementomed.education.domain.memory.MemoryAlgorithmCode;
import com.sherwinzeng.mementomed.education.domain.plan.StudyPlanDepartment;

/**
 * Command for creating or updating a learner's long-term study plan.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record SaveStudyPlanCommand(
        Long learnerId,
        int dailyNewWordTarget,
        String timeZone,
        String memoryAlgorithmCode,
        List<StudyPlanDepartmentCommand> departments
) {
    public SaveStudyPlanCommand {
        departments = List.copyOf(departments);
    }

    public MemoryAlgorithmCode memoryAlgorithm() {
        return MemoryAlgorithmCode.fromCode(memoryAlgorithmCode);
    }

    public ZoneId zoneId() {
        return ZoneId.of(timeZone);
    }

    public List<StudyPlanDepartment> departmentSelections() {
        return departments.stream().map(StudyPlanDepartmentCommand::toDomain).toList();
    }
}
