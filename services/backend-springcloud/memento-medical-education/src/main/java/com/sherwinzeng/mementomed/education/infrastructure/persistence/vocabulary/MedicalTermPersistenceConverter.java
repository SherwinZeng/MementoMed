package com.sherwinzeng.mementomed.education.infrastructure.persistence.vocabulary;

import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalDepartment;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalTerm;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalTermDifficulty;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalTermType;

/**
 * Converts medical English terms between the domain aggregate and persistence entity.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
final class MedicalTermPersistenceConverter {
    private static final int NOT_DELETED = 0;

    private MedicalTermPersistenceConverter() {
    }

    static MedicalTermEntity toEntity(MedicalTerm term) {
        MedicalTermEntity entity = new MedicalTermEntity();
        entity.setId(term.contextId());
        entity.setTermId(term.termId());
        entity.setEnglishTerm(term.englishTerm());
        entity.setChineseTranslation(term.chineseTranslation());
        entity.setChineseDefinition(term.chineseDefinition());
        entity.setAbbreviation(term.abbreviation());
        entity.setMedicalSystem(term.medicalSystem());
        entity.setTermTypeCode(term.termType().code());
        entity.setDifferentiation(term.differentiation());
        entity.setTermDescription(term.termDescription());
        entity.setClinicalExample(term.clinicalExample());
        entity.setClinicalExampleTranslation(term.clinicalExampleTranslation());
        entity.setKeyPoints(term.keyPoints());
        entity.setClinicalTip(term.clinicalTip());
        entity.setSourceReference(term.sourceReference());
        entity.setPronunciation(term.pronunciation());
        entity.setDepartmentCode(term.department().code());
        entity.setDifficultyCode(term.difficulty().code());
        entity.setCompoundTerm(term.compoundTerm());
        entity.setEnabled(term.enabled());
        entity.setDeleted(NOT_DELETED);
        return entity;
    }

    static MedicalTerm toDomain(MedicalTermEntity entity) {
        Long contextId = entity.getId();
        Long termId = entity.getTermId() == null ? contextId : entity.getTermId();
        MedicalTermType termType = entity.getTermTypeCode() == null
                ? MedicalTermType.DISEASE
                : MedicalTermType.fromCode(entity.getTermTypeCode());
        return MedicalTerm.rehydrate(
                contextId,
                termId,
                entity.getEnglishTerm(),
                entity.getAbbreviation(),
                entity.getChineseTranslation() == null
                        ? entity.getChineseDefinition()
                        : entity.getChineseTranslation(),
                entity.getChineseDefinition(),
                entity.getMedicalSystem(),
                termType,
                entity.getDifferentiation() == null
                        ? entity.getTermDescription()
                        : entity.getDifferentiation(),
                entity.getClinicalExample(),
                entity.getClinicalExampleTranslation(),
                entity.getKeyPoints(),
                entity.getClinicalTip(),
                entity.getSourceReference(),
                entity.getPronunciation(),
                MedicalDepartment.fromCode(entity.getDepartmentCode()),
                MedicalTermDifficulty.fromCode(entity.getDifficultyCode()),
                Boolean.TRUE.equals(entity.getCompoundTerm()),
                Boolean.TRUE.equals(entity.getEnabled())
        );
    }
}
