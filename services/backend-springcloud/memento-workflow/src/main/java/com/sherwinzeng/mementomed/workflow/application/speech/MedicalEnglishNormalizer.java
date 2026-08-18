package com.sherwinzeng.mementomed.workflow.application.speech;

import com.sherwinzeng.mementomed.workflow.domain.catalog.CanonicalMedicalTermDefinition;

/**
 * Applies the canonical English identity normalization used before database deduplication.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public final class MedicalEnglishNormalizer {
    private MedicalEnglishNormalizer() {
    }

    public static String normalize(String englishTerm) {
        return CanonicalMedicalTermDefinition.normalizeEnglish(englishTerm);
    }
}
