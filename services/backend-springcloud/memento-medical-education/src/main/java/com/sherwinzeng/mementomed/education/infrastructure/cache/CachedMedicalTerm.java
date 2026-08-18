package com.sherwinzeng.mementomed.education.infrastructure.cache;

import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalDepartment;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalTerm;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalTermDifficulty;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalTermType;

/**
 * Versioned Redis representation of one department-specific vocabulary context.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
record CachedMedicalTerm(
        Long contextId,
        Long termId,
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
        String departmentCode,
        String difficultyCode,
        boolean compoundTerm,
        boolean enabled
) {
    static CachedMedicalTerm from(MedicalTerm term) {
        return new CachedMedicalTerm(
                term.contextId(),
                term.termId(),
                term.englishTerm(),
                term.abbreviation(),
                term.chineseTranslation(),
                term.chineseDefinition(),
                term.medicalSystem(),
                term.termType().code(),
                term.differentiation(),
                term.clinicalExample(),
                term.clinicalExampleTranslation(),
                term.keyPoints(),
                term.clinicalTip(),
                term.sourceReference(),
                term.pronunciation(),
                term.department().code(),
                term.difficulty().code(),
                term.compoundTerm(),
                term.enabled()
        );
    }

    MedicalTerm toDomain() {
        return MedicalTerm.rehydrate(
                contextId,
                termId,
                englishTerm,
                abbreviation,
                chineseTranslation == null ? chineseDefinition : chineseTranslation,
                chineseDefinition,
                medicalSystem,
                MedicalTermType.fromCode(termTypeCode),
                differentiation,
                clinicalExample,
                clinicalExampleTranslation,
                keyPoints,
                clinicalTip,
                sourceReference,
                pronunciation,
                MedicalDepartment.fromCode(departmentCode),
                MedicalTermDifficulty.fromCode(difficultyCode),
                compoundTerm,
                enabled
        );
    }
}
