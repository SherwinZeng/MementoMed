package com.sherwinzeng.mementomed.education.interfaces.rest.vocabulary;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.sherwinzeng.mementomed.common.application.i18n.MessageLocalizer;
import com.sherwinzeng.mementomed.education.application.vocabulary.MedicalDepartmentOption;
import com.sherwinzeng.mementomed.education.application.vocabulary.MedicalTermView;
import com.sherwinzeng.mementomed.education.application.vocabulary.VocabularyQueryApplicationService;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalDepartment;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalTerm;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalTermDifficulty;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalTermRepository;
import com.sherwinzeng.mementomed.common.interfaces.rest.ApiResponse;

class VocabularyControllerTest {
    private static final MessageLocalizer MESSAGE_LOCALIZER = (messageKey, args) -> switch (messageKey) {
        case "api.response.success" -> "成功";
        case "medical.department.cardiovascular-medicine" -> "心血管";
        case "medical-term.difficulty.clinical" -> "临床";
        case "study.item-type.vocabulary-card" -> "医学英语词卡";
        default -> messageKey;
    };

    private final InMemoryMedicalTermRepository termRepository = new InMemoryMedicalTermRepository();
    private final VocabularyController controller = new VocabularyController(
            new VocabularyQueryApplicationService(termRepository, termIds -> Map.of(), MESSAGE_LOCALIZER),
            MESSAGE_LOCALIZER
    );

    @Test
    void listsDepartmentOptions() {
        ApiResponse<List<MedicalDepartmentOption>> response = controller.listDepartments();

        assertThat(response.code()).isEqualTo("SUCCESS");
        assertThat(response.message()).isEqualTo("成功");
        assertThat(response.data()).hasSize(34);
        assertThat(response.data()).extracting(MedicalDepartmentOption::code)
                .startsWith("cardiovascular_medicine", "respiratory_critical_care")
                .endsWith("nuclear_medicine", "rehabilitation_medicine");
        assertThat(response.data().get(0).displayName()).isEqualTo("心血管");
    }

    @Test
    void listsEnabledMedicalTermsByDepartment() {
        termRepository.save(newCardiovascularTerm());

        ApiResponse<List<MedicalTermView>> response = controller.listTermsByDepartment(
                "cardiovascular_medicine"
        );

        assertThat(response.code()).isEqualTo("SUCCESS");
        assertThat(response.message()).isEqualTo("成功");
        assertThat(response.data()).hasSize(1);
        assertThat(response.data().get(0).englishTerm()).isEqualTo("myocardial infarction");
        assertThat(response.data().get(0).termDescription()).isEqualTo("A common cardiovascular emergency term.");
        assertThat(response.data().get(0).clinicalExampleTranslation())
                .isEqualTo("患者因急性心肌梗死入院。");
        assertThat(response.data().get(0).departmentDisplayName()).isEqualTo("心血管");
        assertThat(response.data().get(0).compoundTerm()).isFalse();
    }

    @Test
    void listsEnabledMedicalTermsByDepartmentPage() {
        for (long index = 1; index <= 101; index++) {
            termRepository.save(newCardiovascularTerm(3000L + index, "cardiovascular term " + index));
        }

        var response = controller.listTermsByDepartmentPage(
                "cardiovascular_medicine",
                100,
                ""
        );

        assertThat(response.code()).isEqualTo("SUCCESS");
        assertThat(response.message()).isEqualTo("成功");
        assertThat(response.data().items()).hasSize(100);
        assertThat(response.data().hasMore()).isTrue();
        assertThat(response.data().nextPageToken()).isEqualTo("100");
    }

    @Test
    void getsMedicalTermDetail() {
        termRepository.save(newCardiovascularTerm());

        ApiResponse<MedicalTermView> response = controller.getTerm(2001L);

        assertThat(response.data().termId()).isEqualTo(2001L);
        assertThat(response.data().studyItemTypeCode()).isEqualTo("vocabulary_card");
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
