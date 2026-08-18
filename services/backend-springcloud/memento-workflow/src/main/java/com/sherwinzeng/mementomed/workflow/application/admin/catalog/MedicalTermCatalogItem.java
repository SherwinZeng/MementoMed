package com.sherwinzeng.mementomed.workflow.application.admin.catalog;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Workflow read model for one canonical medical term and its department memberships.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record MedicalTermCatalogItem(
        Long termId,
        String englishTerm,
        String normalizedEnglish,
        String speechText,
        boolean enabled,
        int contextCount,
        int departmentCount,
        List<String> departmentCodes,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public MedicalTermCatalogItem {
        departmentCodes = List.copyOf(departmentCodes);
    }
}
