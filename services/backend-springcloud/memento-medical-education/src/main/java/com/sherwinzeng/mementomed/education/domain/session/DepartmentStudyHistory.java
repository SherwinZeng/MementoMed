package com.sherwinzeng.mementomed.education.domain.session;

import java.time.LocalDate;

/**
 * Recent new-word allocation history for one medical department.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record DepartmentStudyHistory(int recentSelectionCount, LocalDate lastSelectedDate) {
    public DepartmentStudyHistory {
        if (recentSelectionCount < 0) {
            throw new IllegalArgumentException("recentSelectionCount must not be negative");
        }
    }

    public static DepartmentStudyHistory empty() {
        return new DepartmentStudyHistory(0, null);
    }
}
