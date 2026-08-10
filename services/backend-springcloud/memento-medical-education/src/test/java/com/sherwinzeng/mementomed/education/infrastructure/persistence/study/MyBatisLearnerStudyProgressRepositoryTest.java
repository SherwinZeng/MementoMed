package com.sherwinzeng.mementomed.education.infrastructure.persistence.study;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.sherwinzeng.mementomed.education.domain.memory.MemoryAlgorithmCode;
import com.sherwinzeng.mementomed.education.domain.study.LearnerStudyProgress;
import com.sherwinzeng.mementomed.education.domain.study.StudyItemType;

class MyBatisLearnerStudyProgressRepositoryTest {
    private static final Instant NEXT_REVIEW_AT = Instant.parse("2026-08-11T08:00:00Z");
    private static final Instant LAST_PRACTICED_AT = Instant.parse("2026-08-10T08:00:00Z");

    private final RecordingLearnerStudyProgressMapper progressMapper =
            new RecordingLearnerStudyProgressMapper();
    private final MyBatisLearnerStudyProgressRepository repository =
            new MyBatisLearnerStudyProgressRepository(progressMapper.proxy());

    @Test
    void findsProgressByLearnerAndMedicalStudyItem() {
        progressMapper.selectedEntity = existingEntity();

        Optional<LearnerStudyProgress> progress = repository.findByLearnerIdAndStudyItem(
                1001L,
                2001L,
                StudyItemType.VOCABULARY_CARD
        );

        assertThat(progress).isPresent();
        LearnerStudyProgress foundProgress = progress.orElseThrow();
        assertThat(foundProgress.learnerId()).isEqualTo(1001L);
        assertThat(foundProgress.studyItemType()).isEqualTo(StudyItemType.VOCABULARY_CARD);
        assertThat(foundProgress.memoryAlgorithmCode()).isEqualTo("fsrs");
        assertThat(foundProgress.status()).isEqualTo(LearnerStudyProgress.Status.REVIEWING);
        assertThat(foundProgress.algorithmStateJson()).contains("\"algorithm\":\"fsrs\"");
    }

    @Test
    void insertsProgressWhenBusinessKeyDoesNotExist() {
        progressMapper.selectedEntity = null;
        LearnerStudyProgress progress = newProgress();

        LearnerStudyProgress savedProgress = repository.save(progress);

        LearnerStudyProgressEntity insertedEntity = progressMapper.insertedEntity;

        assertThat(savedProgress).isSameAs(progress);
        assertThat(insertedEntity).isNotNull();
        assertThat(insertedEntity.getLearnerId()).isEqualTo(1001L);
        assertThat(insertedEntity.getStudyItemType()).isEqualTo("vocabulary_card");
        assertThat(insertedEntity.getMemoryAlgorithmCode()).isEqualTo("fsrs");
        assertThat(insertedEntity.getDeleted()).isZero();
        assertThat(insertedEntity.getCreatedAt()).isNotNull();
        assertThat(insertedEntity.getUpdatedAt()).isNotNull();
    }

    @Test
    void updatesProgressWhenBusinessKeyAlreadyExists() {
        LearnerStudyProgressEntity existingEntity = existingEntity();
        progressMapper.selectedEntity = existingEntity;
        LearnerStudyProgress progress = newProgress();

        repository.save(progress);

        LearnerStudyProgressEntity updatedEntity = progressMapper.updatedEntity;

        assertThat(updatedEntity).isNotNull();
        assertThat(updatedEntity.getId()).isEqualTo(existingEntity.getId());
        assertThat(updatedEntity.getCreatedAt()).isEqualTo(existingEntity.getCreatedAt());
        assertThat(updatedEntity.getUpdatedAt()).isNotNull();
        assertThat(updatedEntity.getStatus()).isEqualTo(LearnerStudyProgress.Status.NEW.name());
    }

    private LearnerStudyProgress newProgress() {
        return LearnerStudyProgress.createNew(
                1001L,
                2001L,
                StudyItemType.VOCABULARY_CARD,
                MemoryAlgorithmCode.FSRS.code(),
                NEXT_REVIEW_AT
        );
    }

    private LearnerStudyProgressEntity existingEntity() {
        LearnerStudyProgressEntity entity = new LearnerStudyProgressEntity();
        entity.setId(9001L);
        entity.setLearnerId(1001L);
        entity.setStudyItemId(2001L);
        entity.setStudyItemType("vocabulary_card");
        entity.setMemoryAlgorithmCode("fsrs");
        entity.setStatus(LearnerStudyProgress.Status.REVIEWING.name());
        entity.setNextReviewAt(NEXT_REVIEW_AT);
        entity.setLastPracticedAt(LAST_PRACTICED_AT);
        entity.setPracticeCount(3);
        entity.setLapseCount(1);
        entity.setMasteryLevel(BigDecimal.valueOf(0.5500));
        entity.setMemoryStrength(BigDecimal.valueOf(0.4200));
        entity.setAlgorithmStateJson("{\"algorithm\":\"fsrs\"}");
        entity.setDeleted(0);
        entity.setCreatedAt(Instant.parse("2026-08-01T08:00:00Z"));
        entity.setUpdatedAt(Instant.parse("2026-08-10T08:00:00Z"));
        return entity;
    }

    private static final class RecordingLearnerStudyProgressMapper implements InvocationHandler {
        private LearnerStudyProgressEntity selectedEntity;
        private LearnerStudyProgressEntity insertedEntity;
        private LearnerStudyProgressEntity updatedEntity;

        private LearnerStudyProgressMapper proxy() {
            return (LearnerStudyProgressMapper) Proxy.newProxyInstance(
                    LearnerStudyProgressMapper.class.getClassLoader(),
                    new Class<?>[] {LearnerStudyProgressMapper.class},
                    this
            );
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            return switch (method.getName()) {
                case "selectOne" -> selectedEntity;
                case "insert" -> {
                    insertedEntity = (LearnerStudyProgressEntity) args[0];
                    yield 1;
                }
                case "updateById" -> {
                    updatedEntity = (LearnerStudyProgressEntity) args[0];
                    yield 1;
                }
                case "toString" -> "RecordingLearnerStudyProgressMapper";
                default -> throw new UnsupportedOperationException(method.getName());
            };
        }
    }
}
