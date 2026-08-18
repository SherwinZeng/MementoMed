package com.sherwinzeng.mementomed.workflow.application.admin.catalog;

import java.time.LocalDateTime;

/**
 * Workflow read model containing every persisted field of a department-specific clinical context.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record MedicalTermContextItem(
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
