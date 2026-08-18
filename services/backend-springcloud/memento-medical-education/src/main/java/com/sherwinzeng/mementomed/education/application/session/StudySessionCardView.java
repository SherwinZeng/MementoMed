package com.sherwinzeng.mementomed.education.application.session;

import com.sherwinzeng.mementomed.common.application.i18n.MessageLocalizer;
import com.sherwinzeng.mementomed.education.domain.session.StudySessionItem;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalTerm;

/**
 * Complete vocabulary card inside a persisted daily study session.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record StudySessionCardView(
        String itemId,
        int position,
        String source,
        String status,
        int presentationCount,
        int learningStep,
        Long contextId,
        Long termId,
        String departmentCode,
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
        String clinicalExample,
        String clinicalExampleTranslation,
        String keyPoints,
        String clinicalTip,
        String sourceReference,
        String pronunciation,
        String difficultyCode,
        boolean compoundTerm
) {
    static StudySessionCardView from(
            StudySessionItem item,
            MedicalTerm term,
            MessageLocalizer messageLocalizer
    ) {
        return new StudySessionCardView(
                item.itemId(),
                item.position(),
                item.source().name(),
                item.status().name(),
                item.presentationCount(),
                item.learningStep(),
                term.contextId(),
                term.termId(),
                term.department().code(),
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
                term.clinicalExample(),
                term.clinicalExampleTranslation(),
                term.keyPoints(),
                term.clinicalTip(),
                term.sourceReference(),
                term.pronunciation(),
                term.difficulty().code(),
                term.compoundTerm()
        );
    }
}
