package com.sherwinzeng.mementomed.workflow.application.admin.catalog;

import java.time.LocalDateTime;

/**
 * Workflow read model for one curated medical department and its catalog totals.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record MedicalDepartmentCatalogItem(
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
