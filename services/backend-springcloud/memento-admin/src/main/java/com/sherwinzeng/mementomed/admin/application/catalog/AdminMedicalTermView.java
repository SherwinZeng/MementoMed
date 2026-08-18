package com.sherwinzeng.mementomed.admin.application.catalog;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Administration application view of one canonical medical term.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record AdminMedicalTermView(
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
    public AdminMedicalTermView {
        departmentCodes = List.copyOf(departmentCodes);
    }
}
