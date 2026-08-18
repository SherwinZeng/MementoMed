package com.sherwinzeng.mementomed.workflow.domain.catalog;

import java.util.Objects;

/**
 * Validated department-specific clinical learning context for one canonical medical term.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record MedicalTermContextDefinition(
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
    public MedicalTermContextDefinition {
        if (termId <= 0) {
            throw new IllegalArgumentException("termId must be positive");
        }
        departmentCode = required(departmentCode, 64, "departmentCode");
        englishTerm = required(englishTerm, 255, "englishTerm");
        abbreviation = optional(abbreviation, 255, "abbreviation");
        chineseTranslation = required(chineseTranslation, 255, "chineseTranslation");
        chineseDefinition = required(chineseDefinition, 1024, "chineseDefinition");
        medicalSystem = required(medicalSystem, 64, "medicalSystem");
        termTypeCode = required(termTypeCode, 32, "termTypeCode");
        differentiation = required(differentiation, 2048, "differentiation");
        clinicalExample = required(clinicalExample, 2048, "clinicalExample");
        clinicalExampleTranslation = required(
                clinicalExampleTranslation, 2048, "clinicalExampleTranslation");
        keyPoints = required(keyPoints, 1024, "keyPoints");
        clinicalTip = required(clinicalTip, 2048, "clinicalTip");
        sourceReference = required(sourceReference, 255, "sourceReference");
        pronunciation = required(pronunciation, 255, "pronunciation");
        difficultyCode = required(difficultyCode, 32, "difficultyCode");
    }

    private static String required(String value, int maximumLength, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        String normalized = value.strip();
        if (normalized.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        if (normalized.length() > maximumLength) {
            throw new IllegalArgumentException(fieldName + " must not exceed " + maximumLength + " characters");
        }
        return normalized;
    }

    private static String optional(String value, int maximumLength, String fieldName) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return required(value, maximumLength, fieldName);
    }
}
