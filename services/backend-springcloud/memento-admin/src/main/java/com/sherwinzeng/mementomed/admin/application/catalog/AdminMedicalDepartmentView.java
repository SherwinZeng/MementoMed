package com.sherwinzeng.mementomed.admin.application.catalog;

import java.time.LocalDateTime;

/**
 * Administration application view of one curated medical department.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record AdminMedicalDepartmentView(
        String departmentCode,
        String chineseName,
        String englishName,
        int displayOrder,
        boolean enabled,
        int canonicalTermCount,
        int contextCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
