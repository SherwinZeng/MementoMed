package com.sherwinzeng.mementomed.workflow.domain.speech;

import java.util.Objects;

/**
 * Minimal canonical medical term projection required by the cross-datasource workflow.
 *
 * @param termId canonical term identifier
 * @param englishTerm canonical English term
 * @param normalizedEnglish normalized deduplication key
 * @param enabled whether the term is active
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record CanonicalMedicalTerm(
        long termId,
        String englishTerm,
        String normalizedEnglish,
        boolean enabled
) {
    public CanonicalMedicalTerm {
        if (termId <= 0) {
            throw new IllegalArgumentException("termId must be positive");
        }
        englishTerm = requireText(englishTerm, "englishTerm");
        normalizedEnglish = requireText(normalizedEnglish, "normalizedEnglish");
    }

    private static String requireText(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        String normalized = value.strip();
        if (normalized.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return normalized;
    }
}
