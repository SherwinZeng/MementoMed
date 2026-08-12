package com.sherwinzeng.mementomed.education.application.vocabulary;

import com.sherwinzeng.mementomed.education.application.common.MessageLocalizer;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalTerm;

/**
 * Learner-facing view of a medical English vocabulary term.
 *
 * <p>The view is used by query APIs and does not expose the mutable domain aggregate directly.
 * Department and difficulty labels include both stable message keys and backend-resolved display
 * names so App and H5 clients can render localized medical taxonomy consistently.</p>
 *
 * @author sherwinzeng <zengxiangruiit@gmail.com>
 * @param termId vocabulary term identifier
 * @param studyItemId study item identifier used by learning progress
 * @param studyItemTypeCode study item type code used by learning progress
 * @param studyItemTypeMessageKey backend i18n message key for the study item type
 * @param studyItemTypeDisplayName localized study item type name resolved by the backend
 * @param englishTerm English medical term
 * @param chineseDefinition Chinese learner-facing definition
 * @param termDescription learner-facing explanation of the medical term
 * @param pronunciation pronunciation or phonetic transcription
 * @param abbreviation common clinical abbreviation or short form
 * @param departmentCode medical department code
 * @param departmentMessageKey backend i18n message key for the department
 * @param departmentDisplayName localized department name resolved by the backend
 * @param difficultyCode medical term difficulty code
 * @param difficultyMessageKey backend i18n message key for the difficulty
 * @param difficultyDisplayName localized difficulty name resolved by the backend
 * @param difficultyLevel ascending medical term difficulty level
 * @param compoundTerm whether this term is a compound medical expression
 * @param clinicalExample clinical usage example
 * @param enabled whether learners can practice this term
 */
public record MedicalTermView(
        Long termId,
        Long studyItemId,
        String studyItemTypeCode,
        String studyItemTypeMessageKey,
        String studyItemTypeDisplayName,
        String englishTerm,
        String chineseDefinition,
        String termDescription,
        String pronunciation,
        String abbreviation,
        String departmentCode,
        String departmentMessageKey,
        String departmentDisplayName,
        String difficultyCode,
        String difficultyMessageKey,
        String difficultyDisplayName,
        int difficultyLevel,
        boolean compoundTerm,
        String clinicalExample,
        boolean enabled
) {
    /**
     * Converts a medical term aggregate to a query view.
     *
     * @param term medical term aggregate
     * @param messageLocalizer backend message localizer
     * @return learner-facing medical term view
     */
    public static MedicalTermView from(MedicalTerm term, MessageLocalizer messageLocalizer) {
        return new MedicalTermView(
                term.termId(),
                term.studyItemId(),
                term.studyItemType().code(),
                term.studyItemType().messageKey(),
                messageLocalizer.resolve(term.studyItemType().messageKey()),
                term.englishTerm(),
                term.chineseDefinition(),
                term.termDescription(),
                term.pronunciation(),
                term.abbreviation(),
                term.department().code(),
                term.department().messageKey(),
                messageLocalizer.resolve(term.department().messageKey()),
                term.difficulty().code(),
                term.difficulty().messageKey(),
                messageLocalizer.resolve(term.difficulty().messageKey()),
                term.difficulty().level(),
                term.compoundTerm(),
                term.clinicalExample(),
                term.enabled()
        );
    }
}
