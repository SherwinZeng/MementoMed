package com.sherwinzeng.mementomed.education.infrastructure.persistence.vocabulary;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalDepartment;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalTerm;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalTermDifficulty;

class MyBatisMedicalTermRepositoryTest {
    private final RecordingMedicalTermMapper termMapper = new RecordingMedicalTermMapper();
    private final MyBatisMedicalTermRepository repository =
            new MyBatisMedicalTermRepository(termMapper.proxy());

    @Test
    void findsMedicalTermById() {
        termMapper.selectedEntity = myocardialInfarctionEntity();

        Optional<MedicalTerm> term = repository.findById(2001L);

        assertThat(term).isPresent();
        MedicalTerm foundTerm = term.orElseThrow();
        assertThat(foundTerm.termId()).isEqualTo(2001L);
        assertThat(foundTerm.englishTerm()).isEqualTo("myocardial infarction");
        assertThat(foundTerm.termDescription()).isEqualTo("A common cardiovascular emergency term.");
        assertThat(foundTerm.clinicalExampleTranslation())
                .isEqualTo("患者因急性心肌梗死入院。");
        assertThat(foundTerm.department()).isEqualTo(MedicalDepartment.CARDIOVASCULAR_MEDICINE);
        assertThat(foundTerm.difficulty()).isEqualTo(MedicalTermDifficulty.CLINICAL);
        assertThat(foundTerm.compoundTerm()).isFalse();
        assertThat(foundTerm.enabled()).isTrue();
    }

    @Test
    void restoresCompoundMedicalTermFlag() {
        termMapper.selectedEntity = compoundCardiovascularEntity();

        Optional<MedicalTerm> term = repository.findById(3001L);

        assertThat(term).isPresent();
        assertThat(term.orElseThrow().compoundTerm()).isTrue();
    }

    @Test
    void listsEnabledTermsByMedicalDepartment() {
        termMapper.selectedEntities = List.of(myocardialInfarctionEntity());

        List<MedicalTerm> terms = repository.findEnabledByDepartment(
                MedicalDepartment.CARDIOVASCULAR_MEDICINE
        );

        assertThat(terms).hasSize(1);
        assertThat(terms.get(0).abbreviation()).isEqualTo("MI");
        assertThat(termMapper.selectListCalled).isTrue();
    }

    @Test
    void listsEnabledTermsByMedicalDepartmentPage() {
        termMapper.selectedEntities = List.of(myocardialInfarctionEntity());

        List<MedicalTerm> terms = repository.findEnabledByDepartment(
                MedicalDepartment.CARDIOVASCULAR_MEDICINE,
                100,
                101
        );

        assertThat(terms).hasSize(1);
        assertThat(terms.get(0).englishTerm()).isEqualTo("myocardial infarction");
        assertThat(termMapper.selectListCalled).isTrue();
    }

    @Test
    void insertsMedicalTermWhenIdDoesNotExist() {
        termMapper.selectedEntity = null;
        MedicalTerm term = newCardiovascularTerm();

        MedicalTerm savedTerm = repository.save(term);

        MedicalTermEntity insertedEntity = termMapper.insertedEntity;

        assertThat(savedTerm).isSameAs(term);
        assertThat(insertedEntity).isNotNull();
        assertThat(insertedEntity.getId()).isEqualTo(2001L);
        assertThat(insertedEntity.getTermDescription()).isEqualTo("A common cardiovascular emergency term.");
        assertThat(insertedEntity.getClinicalExampleTranslation())
                .isEqualTo("患者因急性心肌梗死入院。");
        assertThat(insertedEntity.getDepartmentCode()).isEqualTo("cardiovascular_medicine");
        assertThat(insertedEntity.getDifficultyCode()).isEqualTo("clinical");
        assertThat(insertedEntity.getCompoundTerm()).isFalse();
        assertThat(insertedEntity.getEnabled()).isTrue();
        assertThat(insertedEntity.getDeleted()).isZero();
        assertThat(insertedEntity.getCreatedAt()).isNotNull();
        assertThat(insertedEntity.getUpdatedAt()).isNotNull();
    }

    @Test
    void updatesMedicalTermWhenIdAlreadyExists() {
        MedicalTermEntity existingEntity = myocardialInfarctionEntity();
        termMapper.selectedEntity = existingEntity;
        MedicalTerm term = newCardiovascularTerm();

        repository.save(term);

        MedicalTermEntity updatedEntity = termMapper.updatedEntity;

        assertThat(updatedEntity).isNotNull();
        assertThat(updatedEntity.getId()).isEqualTo(existingEntity.getId());
        assertThat(updatedEntity.getCreatedAt()).isEqualTo(existingEntity.getCreatedAt());
        assertThat(updatedEntity.getUpdatedAt()).isNotNull();
        assertThat(updatedEntity.getEnglishTerm()).isEqualTo("myocardial infarction");
    }

    private MedicalTerm newCardiovascularTerm() {
        MedicalTerm term = MedicalTerm.create(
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
        term.reviseLearningContent(
                "myocardial necrosis caused by ischemia",
                "A common cardiovascular emergency term.",
                "The patient was admitted with an acute myocardial infarction.",
                "患者因急性心肌梗死入院。"
        );
        return term;
    }

    private MedicalTermEntity myocardialInfarctionEntity() {
        MedicalTermEntity entity = new MedicalTermEntity();
        entity.setId(2001L);
        entity.setEnglishTerm("myocardial infarction");
        entity.setChineseDefinition("myocardial necrosis caused by ischemia");
        entity.setTermDescription("A common cardiovascular emergency term.");
        entity.setPronunciation("mai-uh-KAAR-dee-uhl in-FARK-shun");
        entity.setAbbreviation("MI");
        entity.setDepartmentCode("cardiovascular_medicine");
        entity.setDifficultyCode("clinical");
        entity.setCompoundTerm(Boolean.FALSE);
        entity.setClinicalExample("The patient was admitted with an acute myocardial infarction.");
        entity.setClinicalExampleTranslation("患者因急性心肌梗死入院。");
        entity.setEnabled(Boolean.TRUE);
        entity.setDeleted(0);
        entity.setCreatedAt(Instant.parse("2026-08-01T08:00:00Z"));
        entity.setUpdatedAt(Instant.parse("2026-08-10T08:00:00Z"));
        return entity;
    }

    private MedicalTermEntity compoundCardiovascularEntity() {
        MedicalTermEntity entity = myocardialInfarctionEntity();
        entity.setId(3001L);
        entity.setEnglishTerm("peripheral arterial inflammation");
        entity.setChineseDefinition("外周动脉炎症");
        entity.setTermDescription("A compound cardiovascular expression.");
        entity.setAbbreviation(null);
        entity.setDifficultyCode("advanced");
        entity.setCompoundTerm(Boolean.TRUE);
        return entity;
    }

    private static final class RecordingMedicalTermMapper implements InvocationHandler {
        private MedicalTermEntity selectedEntity;
        private List<MedicalTermEntity> selectedEntities = List.of();
        private MedicalTermEntity insertedEntity;
        private MedicalTermEntity updatedEntity;
        private boolean selectListCalled;

        private MedicalTermMapper proxy() {
            return (MedicalTermMapper) Proxy.newProxyInstance(
                    MedicalTermMapper.class.getClassLoader(),
                    new Class<?>[] {MedicalTermMapper.class},
                    this
            );
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            return switch (method.getName()) {
                case "selectById" -> selectedEntity;
                case "selectList" -> {
                    selectListCalled = true;
                    yield selectedEntities;
                }
                case "insert" -> {
                    insertedEntity = (MedicalTermEntity) args[0];
                    yield 1;
                }
                case "updateById" -> {
                    updatedEntity = (MedicalTermEntity) args[0];
                    yield 1;
                }
                case "toString" -> "RecordingMedicalTermMapper";
                default -> throw new UnsupportedOperationException(method.getName());
            };
        }
    }
}
