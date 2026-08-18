package com.sherwinzeng.mementomed.admin.application.catalog;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Complete administration application view for a canonical medical term and its contexts.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record AdminMedicalTermDetailView(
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
        List<AdminMedicalTermContextView> contexts,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public AdminMedicalTermDetailView {
        departmentCodes = List.copyOf(departmentCodes);
        contexts = List.copyOf(contexts);
    }
}
