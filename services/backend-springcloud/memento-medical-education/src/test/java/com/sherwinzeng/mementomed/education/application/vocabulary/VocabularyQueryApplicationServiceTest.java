package com.sherwinzeng.mementomed.education.application.vocabulary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.sherwinzeng.mementomed.common.application.i18n.MessageLocalizer;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalDepartment;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalTerm;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalTermDifficulty;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalTermRepository;

class VocabularyQueryApplicationServiceTest {
    private static final MessageLocalizer MESSAGE_LOCALIZER = (messageKey, args) -> switch (messageKey) {
        case "medical.department.cardiovascular-medicine" -> "心血管";
        case "medical-term.difficulty.clinical" -> "临床";
        case "study.item-type.vocabulary-card" -> "医学英语词卡";
        default -> messageKey;
    };

    private final InMemoryMedicalTermRepository termRepository = new InMemoryMedicalTermRepository();
    private final VocabularyQueryApplicationService applicationService =
            new VocabularyQueryApplicationService(
                    termRepository,
                    termIds -> Map.of(2001L, "https://cdn.example/medical/2001.mp3"),
                    MESSAGE_LOCALIZER);

    @Test
    void listsMedicalDepartmentOptionsInCurriculumOrder() {
        List<MedicalDepartmentOption> options = applicationService.listDepartmentOptions();

        assertThat(options).hasSize(34);
        assertThat(options).extracting(MedicalDepartmentOption::code)
                .startsWith("cardiovascular_medicine", "respiratory_critical_care")
                .endsWith("nuclear_medicine", "rehabilitation_medicine");
        assertThat(options.get(0).messageKey()).isEqualTo("medical.department.cardiovascular-medicine");
        assertThat(options.get(0).displayName()).isEqualTo("心血管");
        assertThat(options.get(0).displayOrder()).isEqualTo(1);
    }

    @Test
    void listsMedicalTermDifficultyOptionsByLevel() {
        List<MedicalTermDifficultyOption> options = applicationService.listDifficultyOptions();

        assertThat(options).extracting(MedicalTermDifficultyOption::code).containsExactly(
                "foundational",
                "clinical",
                "advanced"
        );
        assertThat(options).extracting(MedicalTermDifficultyOption::level).containsExactly(1, 2, 3);
        assertThat(options.get(1).displayName()).isEqualTo("临床");
    }

    @Test
    void listsEnabledMedicalTermsByDepartment() {
        termRepository.save(newCardiovascularTerm());

        List<MedicalTermView> terms = applicationService.listEnabledTermsByDepartment(
                "cardiovascular_medicine"
        );

        assertThat(terms).hasSize(1);
        MedicalTermView term = terms.get(0);
        assertThat(term.termId()).isEqualTo(2001L);
        assertThat(term.studyItemId()).isEqualTo(2001L);
        assertThat(term.studyItemTypeCode()).isEqualTo("vocabulary_card");
        assertThat(term.studyItemTypeDisplayName()).isEqualTo("医学英语词卡");
        assertThat(term.termDescription()).isEqualTo("A common cardiovascular emergency term.");
        assertThat(term.clinicalExampleTranslation()).isEqualTo("患者因急性心肌梗死入院。");
        assertThat(term.departmentCode()).isEqualTo("cardiovascular_medicine");
        assertThat(term.departmentMessageKey()).isEqualTo("medical.department.cardiovascular-medicine");
        assertThat(term.departmentDisplayName()).isEqualTo("心血管");
        assertThat(term.difficultyCode()).isEqualTo("clinical");
        assertThat(term.difficultyMessageKey()).isEqualTo("medical-term.difficulty.clinical");
        assertThat(term.difficultyDisplayName()).isEqualTo("临床");
        assertThat(term.compoundTerm()).isFalse();
        assertThat(term.audioUrl()).isEqualTo("https://cdn.example/medical/2001.mp3");
    }

    @Test
    void listsEnabledMedicalTermsByDepartmentPage() {
        for (long index = 1; index <= 125; index++) {
            termRepository.save(newCardiovascularTerm(2000L + index, "cardiovascular term " + index));
        }

        MedicalTermPage firstPage = applicationService.listEnabledTermsByDepartmentPage(
                "cardiovascular_medicine",
                100,
                ""
        );
        MedicalTermPage secondPage = applicationService.listEnabledTermsByDepartmentPage(
                "cardiovascular_medicine",
                100,
                firstPage.nextPageToken()
        );

        assertThat(firstPage.items()).hasSize(100);
        assertThat(firstPage.pageSize()).isEqualTo(100);
        assertThat(firstPage.hasMore()).isTrue();
        assertThat(firstPage.nextPageToken()).isEqualTo("100");
        assertThat(secondPage.items()).hasSize(25);
        assertThat(secondPage.hasMore()).isFalse();
        assertThat(secondPage.nextPageToken()).isEmpty();
    }

    @Test
    void findsMedicalTermDetailById() {
        termRepository.save(newCardiovascularTerm());

        Optional<MedicalTermView> term = applicationService.findTermById(2001L);

        assertThat(term).isPresent();
        assertThat(term.orElseThrow().englishTerm()).isEqualTo("myocardial infarction");
        assertThat(term.orElseThrow().abbreviation()).isEqualTo("MI");
    }

    @Test
    void rejectsBlankDepartmentCodeWhenListingTerms() {
        assertThatThrownBy(() -> applicationService.listEnabledTermsByDepartment(" "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("departmentCode must not be blank");
    }

    @Test
    void rejectsMissingMedicalTermWhenRequired() {
        assertThatThrownBy(() -> applicationService.getTermById(9999L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Medical term not found: 9999");
    }

    private MedicalTerm newCardiovascularTerm() {
        return newCardiovascularTerm(2001L, "myocardial infarction");
    }

    private MedicalTerm newCardiovascularTerm(Long termId, String englishTerm) {
        MedicalTerm term = MedicalTerm.create(
                termId,
                englishTerm,
                "myocardial necrosis caused by ischemia",
                "A common cardiovascular emergency term.",
                "mai-uh-KAAR-dee-uhl in-FARK-shun",
                "MI",
                MedicalDepartment.CARDIOVASCULAR_MEDICINE,
                MedicalTermDifficulty.CLINICAL,
                "The patient was admitted with an acute myocardial infarction."
        );
        term.reviseLearningContent(
                "myocardial necrosis caused by ischemia",
                "A common cardiovascular emergency term.",
                "The patient was admitted with an acute myocardial infarction.",
                "患者因急性心肌梗死入院。"
        );
        return term;
    }

    private static final class InMemoryMedicalTermRepository implements MedicalTermRepository {
        private final List<MedicalTerm> terms = new ArrayList<>();

        @Override
        public Optional<MedicalTerm> findById(Long termId) {
            return terms.stream()
                    .filter(term -> term.termId().equals(termId))
                    .findFirst();
        }

        @Override
        public List<MedicalTerm> findEnabledByDepartment(MedicalDepartment department) {
            return terms.stream()
                    .filter(MedicalTerm::enabled)
                    .filter(term -> term.department() == department)
                    .toList();
        }

        @Override
        public MedicalTerm save(MedicalTerm term) {
            terms.removeIf(existingTerm -> existingTerm.termId().equals(term.termId()));
            terms.add(term);
            return term;
        }
    }

}
