package com.sherwinzeng.mementomed.education.application.vocabulary;

import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalTerm;

/**
 * Learner-facing view of a medical English vocabulary term.
 *
 * <p>The view is used by query APIs and does not expose the mutable domain aggregate directly.
 * Department and difficulty names are represented by i18n message keys so different clients can
 * render localized labels consistently.</p>
 *
 * @author sherwinzeng <zengxiangruiit@gmail.com>
 * @param termId vocabulary term identifier
 * @param studyItemId study item identifier used by learning progress
 * @param studyItemTypeCode study item type code used by learning progress
 * @param englishTerm English medical term
 * @param chineseDefinition Chinese learner-facing definition
 * @param pronunciation pronunciation or phonetic transcription
 * @param abbreviation common clinical abbreviation
 * @param departmentCode medical department code
 * @param departmentMessageKey backend i18n message key for the department
 * @param difficultyCode medical term difficulty code
 * @param difficultyMessageKey backend i18n message key for the difficulty
 * @param difficultyLevel ascending medical term difficulty level
 * @param clinicalExample clinical usage example
 * @param enabled whether learners can practice this term
 */
public record MedicalTermView(
        Long termId,
        Long studyItemId,
        String studyItemTypeCode,
        String englishTerm,
        String chineseDefinition,
        String pronunciation,
        String abbreviation,
        String departmentCode,
        String departmentMessageKey,
        String difficultyCode,
        String difficultyMessageKey,
        int difficultyLevel,
        String clinicalExample,
        boolean enabled
) {
    /**
     * Converts a medical term aggregate to a query view.
     *
     * @param term medical term aggregate
     * @return learner-facing medical term view
     */
    public static MedicalTermView from(MedicalTerm term) {
        return new MedicalTermView(
                term.termId(),
                term.studyItemId(),
                term.studyItemType().code(),
                term.englishTerm(),
                term.chineseDefinition(),
                term.pronunciation(),
                term.abbreviation(),
                term.department().code(),
                term.department().messageKey(),
                term.difficulty().code(),
                term.difficulty().messageKey(),
                term.difficulty().level(),
                term.clinicalExample(),
                term.enabled()
        );
    }
}
