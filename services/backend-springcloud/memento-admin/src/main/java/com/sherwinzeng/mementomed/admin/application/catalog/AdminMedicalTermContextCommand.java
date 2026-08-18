package com.sherwinzeng.mementomed.admin.application.catalog;

/**
 * Administration command containing the complete clinical vocabulary context input.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record AdminMedicalTermContextCommand(
        long termId,
        String departmentCode,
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
        boolean enabled
) {
}
