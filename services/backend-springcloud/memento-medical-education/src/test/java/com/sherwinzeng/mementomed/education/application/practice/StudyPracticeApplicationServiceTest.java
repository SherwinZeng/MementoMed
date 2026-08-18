package com.sherwinzeng.mementomed.education.application.practice;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.sherwinzeng.mementomed.education.domain.memory.EbbinghausMemorySchedulingPolicy;
import com.sherwinzeng.mementomed.education.domain.memory.FsrsMemorySchedulingPolicy;
import com.sherwinzeng.mementomed.education.domain.memory.MemoryAlgorithmCode;
import com.sherwinzeng.mementomed.education.domain.memory.MemorySchedulingPolicyRegistry;
import com.sherwinzeng.mementomed.education.domain.memory.Sm2MemorySchedulingPolicy;
import com.sherwinzeng.mementomed.education.domain.memory.conversion.MemoryMigrationGuardPolicy;
import com.sherwinzeng.mementomed.education.domain.study.LearnerStudyProgress;
import com.sherwinzeng.mementomed.education.domain.study.LearnerStudyProgressRepository;
import com.sherwinzeng.mementomed.education.domain.study.PracticeFeedback;
import com.sherwinzeng.mementomed.education.domain.study.StudyItemType;

class StudyPracticeApplicationServiceTest {
    private static final Instant PRACTICED_AT = Instant.parse("2026-08-10T08:00:00Z");

    private final InMemoryLearnerStudyProgressRepository progressRepository =
            new InMemoryLearnerStudyProgressRepository();
    private final StudyPracticeApplicationService applicationService = new StudyPracticeApplicationService(
            () -> progressRepository,
            new MemorySchedulingPolicyRegistry(List.of(
                    new EbbinghausMemorySchedulingPolicy(),
                    new Sm2MemorySchedulingPolicy(),
                    new FsrsMemorySchedulingPolicy()
            )),
            new MemoryMigrationGuardPolicy()
    );

    @Test
    void createsProgressAndAppliesSelectedMemoryAlgorithm() {
        SubmitPracticeAttemptCommand command = newCommand(MemoryAlgorithmCode.FSRS, PracticeFeedback.GOOD);

        LearnerStudyProgress progress = applicationService.submitPracticeAttempt(command);

        assertThat(progress.memoryAlgorithmCode()).isEqualTo("fsrs");
        assertThat(progress.practiceCount()).isEqualTo(1);
        assertThat(progress.nextReviewAt()).isEqualTo(PRACTICED_AT.plus(Duration.ofDays(2)));
        assertThat(progress.algorithmStateJson()).contains("\"algorithm\":\"fsrs\"");
        assertThat(progressRepository.findByLearnerIdAndStudyItem(
                command.learnerId(),
                command.studyItemId(),
                command.studyItemType()
        )).containsSame(progress);
    }

    @Test
    void usesExistingProgressAlgorithmDuringPracticeSubmission() {
        LearnerStudyProgress existingProgress = LearnerStudyProgress.createNew(
                1001L,
                2001L,
                StudyItemType.VOCABULARY_CARD,
                MemoryAlgorithmCode.SM2.code(),
                PRACTICED_AT
        );
        progressRepository.save(existingProgress);

        SubmitPracticeAttemptCommand command = newCommand(MemoryAlgorithmCode.FSRS, PracticeFeedback.GOOD);

        LearnerStudyProgress progress = applicationService.submitPracticeAttempt(command);

        assertThat(progress).isSameAs(existingProgress);
        assertThat(progress.memoryAlgorithmCode()).isEqualTo("sm2");
        assertThat(progress.nextReviewAt()).isEqualTo(PRACTICED_AT.plus(Duration.ofDays(1)));
        assertThat(progress.algorithmStateJson()).contains("\"algorithm\":\"sm2\"");
    }

    @Test
    void rejectsPracticeSubmissionWhenRepositoryIsUnavailable() {
        StudyPracticeApplicationService service = new StudyPracticeApplicationService(
                () -> null,
                new MemorySchedulingPolicyRegistry(List.of(
                        new EbbinghausMemorySchedulingPolicy(),
                        new Sm2MemorySchedulingPolicy(),
                        new FsrsMemorySchedulingPolicy()
                )),
                new MemoryMigrationGuardPolicy()
        );

        assertThatThrownBy(() -> service.submitPracticeAttempt(newCommand(
                MemoryAlgorithmCode.FSRS,
                PracticeFeedback.GOOD
        )))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("LearnerStudyProgressRepository bean is required");
    }

    @Test
    void capsReviewIntervalWhileMigrationGuardIsActive() {
        LearnerStudyProgress convertedProgress = LearnerStudyProgress.rehydrate(
                1001L,
                2001L,
                StudyItemType.VOCABULARY_CARD,
                MemoryAlgorithmCode.SM2.code(),
                LearnerStudyProgress.Status.REVIEWING,
                PRACTICED_AT,
                PRACTICED_AT.minus(Duration.ofDays(15)),
                12,
                2,
                BigDecimal.valueOf(0.8),
                BigDecimal.valueOf(0.7),
                """
                        {"algorithm":"sm2","easeFactor":2.1,"repetition":4,"intervalDays":15,
                        "lastQuality":4,"migrationSourceAlgorithm":"fsrs","migrationConfidence":"MEDIUM",
                        "migrationGuardReviewsRemaining":2,"migrationGuardMaxInterval":"PT24H"}
                        """
        );
        progressRepository.save(convertedProgress);

        LearnerStudyProgress progress = applicationService.submitPracticeAttempt(
                newCommand(MemoryAlgorithmCode.SM2, PracticeFeedback.GOOD)
        );

        assertThat(progress.nextReviewAt()).isEqualTo(PRACTICED_AT.plus(Duration.ofDays(1)));
        assertThat(progress.algorithmStateJson())
                .contains("\"migrationGuardReviewsRemaining\":1")
                .contains("\"migrationSourceAlgorithm\":\"fsrs\"");
    }

    private SubmitPracticeAttemptCommand newCommand(
            MemoryAlgorithmCode memoryAlgorithmCode,
            PracticeFeedback feedback
    ) {
        return new SubmitPracticeAttemptCommand(
                1001L,
                2001L,
                StudyItemType.VOCABULARY_CARD,
                memoryAlgorithmCode.code(),
                true,
                feedback,
                BigDecimal.valueOf(100),
                Duration.ofSeconds(18),
                false,
                PRACTICED_AT
        );
    }

    private static final class InMemoryLearnerStudyProgressRepository
            implements LearnerStudyProgressRepository {
        private final Map<StudyProgressKey, LearnerStudyProgress> progressStorage = new HashMap<>();

        @Override
        public Optional<LearnerStudyProgress> findByLearnerIdAndStudyItem(
                Long learnerId,
                Long studyItemId,
                StudyItemType studyItemType
        ) {
            return Optional.ofNullable(progressStorage.get(new StudyProgressKey(
                    learnerId,
                    studyItemId,
                    studyItemType
            )));
        }

        @Override
        public Optional<LearnerStudyProgress> findByLearnerIdAndStudyItemForUpdate(
                Long learnerId,
                Long studyItemId,
                StudyItemType studyItemType
        ) {
            return findByLearnerIdAndStudyItem(learnerId, studyItemId, studyItemType);
        }

        @Override
        public LearnerStudyProgress save(LearnerStudyProgress progress) {
            progressStorage.put(
                    new StudyProgressKey(
                            progress.learnerId(),
                            progress.studyItemId(),
                            progress.studyItemType()
                    ),
                    progress
            );
            return progress;
        }

        @Override
        public List<LearnerStudyProgress> findDueVocabularyByLearnerId(Long learnerId, Instant dueAt, int limit) {
            return List.of();
        }

        @Override
        public long countDueVocabularyByLearnerId(Long learnerId, Instant dueAt) {
            return 0;
        }

        @Override
        public List<LearnerStudyProgress> findAllByLearnerId(Long learnerId) {
            return progressStorage.values().stream()
                    .filter(progress -> progress.learnerId().equals(learnerId))
                    .toList();
        }

        @Override
        public List<LearnerStudyProgress> findAllByLearnerIdForUpdate(Long learnerId) {
            return findAllByLearnerId(learnerId);
        }
    }

    private record StudyProgressKey(Long learnerId, Long studyItemId, StudyItemType studyItemType) {
    }
}
