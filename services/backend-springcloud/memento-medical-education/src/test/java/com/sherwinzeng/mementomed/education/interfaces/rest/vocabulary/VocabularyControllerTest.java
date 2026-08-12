package com.sherwinzeng.mementomed.education.interfaces.rest.vocabulary;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.sherwinzeng.mementomed.education.application.vocabulary.MedicalDepartmentOption;
import com.sherwinzeng.mementomed.education.application.vocabulary.MedicalTermView;
import com.sherwinzeng.mementomed.education.application.vocabulary.VocabularyQueryApplicationService;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalDepartment;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalTerm;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalTermDifficulty;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalTermRepository;
import com.sherwinzeng.mementomed.education.interfaces.rest.common.ApiResponse;

class VocabularyControllerTest {
    private final InMemoryMedicalTermRepository termRepository = new InMemoryMedicalTermRepository();
    private final VocabularyController controller = new VocabularyController(
            new VocabularyQueryApplicationService(termRepository)
    );

    @Test
    void listsDepartmentOptions() {
        ApiResponse<List<MedicalDepartmentOption>> response = controller.listDepartments();

        assertThat(response.code()).isEqualTo("SUCCESS");
        assertThat(response.data()).extracting(MedicalDepartmentOption::code).containsExactly(
                "cardiovascular_medicine",
                "neurology",
                "laboratory_medicine",
                "medical_imaging",
                "obstetrics_and_gynecology"
        );
    }

    @Test
    void listsEnabledMedicalTermsByDepartment() {
        termRepository.save(newCardiovascularTerm());

        ApiResponse<List<MedicalTermView>> response = controller.listTermsByDepartment(
                "cardiovascular_medicine"
        );

        assertThat(response.code()).isEqualTo("SUCCESS");
        assertThat(response.data()).hasSize(1);
        assertThat(response.data().get(0).englishTerm()).isEqualTo("myocardial infarction");
    }

    @Test
    void getsMedicalTermDetail() {
        termRepository.save(newCardiovascularTerm());

        ApiResponse<MedicalTermView> response = controller.getTerm(2001L);

        assertThat(response.data().termId()).isEqualTo(2001L);
        assertThat(response.data().studyItemTypeCode()).isEqualTo("vocabulary_card");
    }

    private MedicalTerm newCardiovascularTerm() {
        return MedicalTerm.create(
                2001L,
                "myocardial infarction",
                "myocardial necrosis caused by ischemia",
                "mai-uh-KAAR-dee-uhl in-FARK-shun",
                "MI",
                MedicalDepartment.CARDIOVASCULAR_MEDICINE,
                MedicalTermDifficulty.CLINICAL,
                "The patient was admitted with an acute myocardial infarction."
        );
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
