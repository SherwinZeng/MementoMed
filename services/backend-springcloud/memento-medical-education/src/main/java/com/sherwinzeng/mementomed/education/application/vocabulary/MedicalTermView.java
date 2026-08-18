package com.sherwinzeng.mementomed.education.application.vocabulary;

import com.sherwinzeng.mementomed.common.application.i18n.MessageLocalizer;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalTerm;

/**
 * Complete learner-facing view of one department-specific vocabulary context.
 *
 * <p>Every curated workbook field is explicit in this contract so App and H5 clients do not need
 * to infer clinical meaning from a generic description blob.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record MedicalTermView(
        Long contextId,
        Long termId,
        Long studyItemId,
        String studyItemTypeCode,
        String studyItemTypeMessageKey,
        String studyItemTypeDisplayName,
        String departmentCode,
        String departmentMessageKey,
        String departmentDisplayName,
        String departmentEnglishName,
        String englishTerm,
        String abbreviation,
        String chineseTranslation,
        String chineseDefinition,
        String medicalSystem,
        String termTypeCode,
        String termTypeDisplayName,
        String differentiation,
        String termDescription,
        String clinicalExample,
        String clinicalExampleTranslation,
        String keyPoints,
        String clinicalTip,
        String sourceReference,
        String pronunciation,
        String difficultyCode,
        String difficultyMessageKey,
        String difficultyDisplayName,
        int difficultyLevel,
        boolean compoundTerm,
        boolean enabled,
        String audioUrl
) {
    public static MedicalTermView from(MedicalTerm term, MessageLocalizer messageLocalizer) {
        return from(term, messageLocalizer, "");
    }

    public static MedicalTermView from(
            MedicalTerm term,
            MessageLocalizer messageLocalizer,
            String audioUrl
    ) {
        return new MedicalTermView(
                term.contextId(),
                term.termId(),
                term.studyItemId(),
                term.studyItemType().code(),
                term.studyItemType().messageKey(),
                messageLocalizer.resolve(term.studyItemType().messageKey()),
                term.department().code(),
                term.department().messageKey(),
                messageLocalizer.resolve(term.department().messageKey()),
                term.department().englishName(),
                term.englishTerm(),
                term.abbreviation(),
                term.chineseTranslation(),
                term.chineseDefinition(),
                term.medicalSystem(),
                term.termType().code(),
                term.termType().displayName(),
                term.differentiation(),
                term.termDescription(),
                term.clinicalExample(),
                term.clinicalExampleTranslation(),
                term.keyPoints(),
                term.clinicalTip(),
                term.sourceReference(),
                term.pronunciation(),
                term.difficulty().code(),
                term.difficulty().messageKey(),
                messageLocalizer.resolve(term.difficulty().messageKey()),
                term.difficulty().level(),
                term.compoundTerm(),
                term.enabled(),
                audioUrl == null ? "" : audioUrl
        );
    }
}
