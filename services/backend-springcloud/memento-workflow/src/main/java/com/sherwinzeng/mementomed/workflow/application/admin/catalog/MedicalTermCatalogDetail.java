package com.sherwinzeng.mementomed.workflow.application.admin.catalog;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Complete Workflow read model for one canonical medical term and all active clinical contexts.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record MedicalTermCatalogDetail(
        Long termId,
        String englishTerm,
        String normalizedEnglish,
        boolean enabled,
        boolean deleted,
        String speechText,
        String speechProfileSource,
        Long speechProfileRevision,
        LocalDateTime speechProfileCreatedAt,
        LocalDateTime speechProfileUpdatedAt,
        int contextCount,
        int departmentCount,
        List<String> departmentCodes,
        List<MedicalTermContextItem> contexts,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public MedicalTermCatalogDetail {
        departmentCodes = List.copyOf(departmentCodes);
        contexts = List.copyOf(contexts);
    }
}
