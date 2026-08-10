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
        assertThat(foundTerm.department()).isEqualTo(MedicalDepartment.CARDIOVASCULAR_MEDICINE);
        assertThat(foundTerm.difficulty()).isEqualTo(MedicalTermDifficulty.CLINICAL);
        assertThat(foundTerm.enabled()).isTrue();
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
    void insertsMedicalTermWhenIdDoesNotExist() {
        termMapper.selectedEntity = null;
        MedicalTerm term = newCardiovascularTerm();

        MedicalTerm savedTerm = repository.save(term);

        MedicalTermEntity insertedEntity = termMapper.insertedEntity;

        assertThat(savedTerm).isSameAs(term);
        assertThat(insertedEntity).isNotNull();
        assertThat(insertedEntity.getId()).isEqualTo(2001L);
        assertThat(insertedEntity.getDepartmentCode()).isEqualTo("cardiovascular_medicine");
        assertThat(insertedEntity.getDifficultyCode()).isEqualTo("clinical");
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

    private MedicalTermEntity myocardialInfarctionEntity() {
        MedicalTermEntity entity = new MedicalTermEntity();
        entity.setId(2001L);
        entity.setEnglishTerm("myocardial infarction");
        entity.setChineseDefinition("myocardial necrosis caused by ischemia");
        entity.setPronunciation("mai-uh-KAAR-dee-uhl in-FARK-shun");
        entity.setAbbreviation("MI");
        entity.setDepartmentCode("cardiovascular_medicine");
        entity.setDifficultyCode("clinical");
        entity.setClinicalExample("The patient was admitted with an acute myocardial infarction.");
        entity.setEnabled(Boolean.TRUE);
        entity.setDeleted(0);
        entity.setCreatedAt(Instant.parse("2026-08-01T08:00:00Z"));
        entity.setUpdatedAt(Instant.parse("2026-08-10T08:00:00Z"));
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
