package com.sherwinzeng.mementomed.workflow.domain.catalog;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Objects;

/**
 * Validated canonical medical term identity and provider-neutral speech input.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record CanonicalMedicalTermDefinition(
        String englishTerm,
        String speechText,
        boolean enabled
) {
    private static final int MAX_ENGLISH_TERM_LENGTH = 255;
    private static final int MAX_SPEECH_TEXT_LENGTH = 1024;

    public CanonicalMedicalTermDefinition {
        englishTerm = requireText(englishTerm, MAX_ENGLISH_TERM_LENGTH, "englishTerm");
        speechText = requireText(speechText, MAX_SPEECH_TEXT_LENGTH, "speechText");
    }

    /**
     * Returns the stable database deduplication key for canonical English identity.
     *
     * @return case-folded and whitespace-normalized English identity
     */
    public String normalizedEnglish() {
        return normalizeEnglish(englishTerm);
    }

    /**
     * Normalizes medical English consistently for administration and speech-release deduplication.
     *
     * @param value untrusted English term
     * @return canonical identity key
     */
    public static String normalizeEnglish(String value) {
        Objects.requireNonNull(value, "englishTerm must not be null");
        String normalized = Normalizer.normalize(value, Normalizer.Form.NFKC)
                .strip()
                .replaceAll("\\s+", " ")
                .toLowerCase(Locale.ROOT);
        if (normalized.isBlank()) {
            throw new IllegalArgumentException("englishTerm must not be blank");
        }
        if (normalized.length() > MAX_ENGLISH_TERM_LENGTH) {
            throw new IllegalArgumentException("englishTerm must not exceed 255 characters");
        }
        return normalized;
    }

    private static String requireText(String value, int maximumLength, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        String normalized = value.strip().replaceAll("\\s+", " ");
        if (normalized.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        if (normalized.length() > maximumLength) {
            throw new IllegalArgumentException(fieldName + " must not exceed " + maximumLength + " characters");
        }
        return normalized;
    }
}
