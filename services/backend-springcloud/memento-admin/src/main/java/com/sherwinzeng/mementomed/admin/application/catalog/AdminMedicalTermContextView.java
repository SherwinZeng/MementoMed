package com.sherwinzeng.mementomed.admin.application.catalog;

import java.time.LocalDateTime;

/**
 * Administration application view containing every field of one medical clinical context.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record AdminMedicalTermContextView(
        Long contextId,
        Long termId,
        String departmentCode,
        String departmentChineseName,
        String departmentEnglishName,
        String englishTerm,
        String abbreviation,
        String chineseTranslation,
        String chineseDefinition,
        String medicalSystem,
        String termTypeCode,
        String differentiation,
        String clinicalExample,
        String clinicalExampleTranslation,
        String keyPoints,
        String clinicalTip,
        String sourceReference,
        String pronunciation,
        String difficultyCode,
        boolean compoundTerm,
        boolean enabled,
        boolean deleted,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
