package com.sherwinzeng.mementomed.education.infrastructure.persistence.vocabulary;

import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalDepartment;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalTerm;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalTermDifficulty;

/**
 * Converts medical English terms between the domain aggregate and persistence entity.
 *
 * @author sherwinzeng <zengxiangruiit@gmail.com>
 */
final class MedicalTermPersistenceConverter {
    private static final int NOT_DELETED = 0;

    private MedicalTermPersistenceConverter() {
    }

    static MedicalTermEntity toEntity(MedicalTerm term) {
        MedicalTermEntity entity = new MedicalTermEntity();
        entity.setId(term.termId());
        entity.setEnglishTerm(term.englishTerm());
        entity.setChineseDefinition(term.chineseDefinition());
        entity.setTermDescription(term.termDescription());
        entity.setPronunciation(term.pronunciation());
        entity.setAbbreviation(term.abbreviation());
        entity.setDepartmentCode(term.department().code());
        entity.setDifficultyCode(term.difficulty().code());
        entity.setCompoundTerm(term.compoundTerm());
        entity.setClinicalExample(term.clinicalExample());
        entity.setEnabled(term.enabled());
        entity.setDeleted(NOT_DELETED);
        return entity;
    }

    static MedicalTerm toDomain(MedicalTermEntity entity) {
        return MedicalTerm.rehydrate(
                entity.getId(),
                entity.getEnglishTerm(),
                entity.getChineseDefinition(),
                entity.getTermDescription(),
                entity.getPronunciation(),
                entity.getAbbreviation(),
                MedicalDepartment.fromCode(entity.getDepartmentCode()),
                MedicalTermDifficulty.fromCode(entity.getDifficultyCode()),
                Boolean.TRUE.equals(entity.getCompoundTerm()),
                entity.getClinicalExample(),
                Boolean.TRUE.equals(entity.getEnabled())
        );
    }
}
