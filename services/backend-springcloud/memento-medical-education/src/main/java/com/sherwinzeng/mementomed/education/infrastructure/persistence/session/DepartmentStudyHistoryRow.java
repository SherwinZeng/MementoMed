package com.sherwinzeng.mementomed.education.infrastructure.persistence.session;

import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

/**
 * Query projection for recent department allocation statistics.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
public class DepartmentStudyHistoryRow {
    private String departmentCode;
    private Integer recentSelectionCount;
    private LocalDate lastSelectedDate;
}
