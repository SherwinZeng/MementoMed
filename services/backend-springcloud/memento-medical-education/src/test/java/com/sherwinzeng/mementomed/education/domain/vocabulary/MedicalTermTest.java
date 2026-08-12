package com.sherwinzeng.mementomed.education.domain.vocabulary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import com.sherwinzeng.mementomed.education.domain.study.StudyItemType;

class MedicalTermTest {
    @Test
    void restoresMedicalDepartmentFromStableCode() {
        MedicalDepartment department = MedicalDepartment.fromCode("medical_imaging");

        assertThat(department).isEqualTo(MedicalDepartment.MEDICAL_IMAGING);
        assertThat(department.messageKey()).isEqualTo("medical.department.medical-imaging");
    }

    @Test
    void restoresMedicalTermDifficultyFromStableCode() {
        MedicalTermDifficulty difficulty = MedicalTermDifficulty.fromCode("clinical");

        assertThat(difficulty).isEqualTo(MedicalTermDifficulty.CLINICAL);
        assertThat(difficulty.level()).isEqualTo(2);
        assertThat(difficulty.messageKey()).isEqualTo("medical-term.difficulty.clinical");
    }

    @Test
    void createsEnabledMedicalVocabularyCard() {
        MedicalTerm term = newCardiovascularTerm();

        assertThat(term.termId()).isEqualTo(2001L);
        assertThat(term.studyItemId()).isEqualTo(2001L);
        assertThat(term.studyItemType()).isEqualTo(StudyItemType.VOCABULARY_CARD);
        assertThat(term.englishTerm()).isEqualTo("myocardial infarction");
        assertThat(term.termDescription()).isEqualTo("A common cardiovascular emergency term.");
        assertThat(term.abbreviation()).isEqualTo("MI");
        assertThat(term.department()).isEqualTo(MedicalDepartment.CARDIOVASCULAR_MEDICINE);
        assertThat(term.difficulty()).isEqualTo(MedicalTermDifficulty.CLINICAL);
        assertThat(term.compoundTerm()).isFalse();
        assertThat(term.enabled()).isTrue();
    }

    @Test
    void createsCompoundMedicalVocabularyCard() {
        MedicalTerm term = MedicalTerm.createCompound(
                3001L,
                "peripheral arterial inflammation",
                "外周动脉炎症",
                "A compound cardiovascular expression.",
                null,
                null,
                MedicalDepartment.CARDIOVASCULAR_MEDICINE,
                MedicalTermDifficulty.ADVANCED,
                "The term appears in cardiovascular documentation."
        );

        assertThat(term.compoundTerm()).isTrue();
        assertThat(term.termDescription()).isEqualTo("A compound cardiovascular expression.");
        assertThat(term.chineseDefinition()).isEqualTo("外周动脉炎症");
    }

    @Test
    void revisesMedicalLearningMetadataThroughDomainBehavior() {
        MedicalTerm term = newCardiovascularTerm();

        term.reviseLearningContent(
                "acute myocardial necrosis",
                "A revised description for a cardiac injury term.",
                "ECG changes suggested infarction."
        );
        term.moveToDepartment(MedicalDepartment.LABORATORY_MEDICINE);
        term.adjustDifficulty(MedicalTermDifficulty.ADVANCED);
        term.updatePronunciation("mai-uh-KAAR-dee-uhl in-FARK-shun");
        term.updateAbbreviation(null);
        term.disable();

        assertThat(term.chineseDefinition()).isEqualTo("acute myocardial necrosis");
        assertThat(term.termDescription()).isEqualTo("A revised description for a cardiac injury term.");
        assertThat(term.clinicalExample()).isEqualTo("ECG changes suggested infarction.");
        assertThat(term.department()).isEqualTo(MedicalDepartment.LABORATORY_MEDICINE);
        assertThat(term.difficulty()).isEqualTo(MedicalTermDifficulty.ADVANCED);
        assertThat(term.pronunciation()).isEqualTo("mai-uh-KAAR-dee-uhl in-FARK-shun");
        assertThat(term.abbreviation()).isNull();
        assertThat(term.enabled()).isFalse();

        term.enable();

        assertThat(term.enabled()).isTrue();
    }

    @Test
    void rejectsBlankMedicalTermCoreContent() {
        assertThatThrownBy(() -> MedicalTerm.create(
                2001L,
                " ",
                "myocardial necrosis",
                null,
                null,
                MedicalDepartment.CARDIOVASCULAR_MEDICINE,
                MedicalTermDifficulty.CLINICAL,
                null
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("englishTerm must not be blank");
    }

    private MedicalTerm newCardiovascularTerm() {
        return MedicalTerm.create(
                2001L,
                "myocardial infarction",
                "myocardial necrosis caused by ischemia",
                "A common cardiovascular emergency term.",
                "mai-uh-KAAR-dee-uhl in-FARK-shun",
                "MI",
                MedicalDepartment.CARDIOVASCULAR_MEDICINE,
                MedicalTermDifficulty.CLINICAL,
                "The patient was admitted with an acute myocardial infarction."
        );
    }
}
