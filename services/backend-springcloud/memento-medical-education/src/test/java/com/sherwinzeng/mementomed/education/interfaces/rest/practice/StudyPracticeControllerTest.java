package com.sherwinzeng.mementomed.education.interfaces.rest.practice;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;

import com.sherwinzeng.mementomed.education.application.common.MessageLocalizer;
import com.sherwinzeng.mementomed.education.application.memory.MemoryAlgorithmOption;
import com.sherwinzeng.mementomed.education.application.memory.MemoryAlgorithmQueryApplicationService;
import com.sherwinzeng.mementomed.education.application.practice.StudyPracticeApplicationService;
import com.sherwinzeng.mementomed.education.domain.memory.EbbinghausMemorySchedulingPolicy;
import com.sherwinzeng.mementomed.education.domain.memory.FsrsMemorySchedulingPolicy;
import com.sherwinzeng.mementomed.education.domain.memory.MemorySchedulingPolicyRegistry;
import com.sherwinzeng.mementomed.education.domain.memory.Sm2MemorySchedulingPolicy;
import com.sherwinzeng.mementomed.education.domain.study.LearnerStudyProgress;
import com.sherwinzeng.mementomed.education.domain.study.LearnerStudyProgressRepository;
import com.sherwinzeng.mementomed.education.domain.study.PracticeFeedback;
import com.sherwinzeng.mementomed.education.domain.study.StudyItemType;
import com.sherwinzeng.mementomed.education.interfaces.rest.common.ApiResponse;

class StudyPracticeControllerTest {
    private static final Instant PRACTICED_AT = Instant.parse("2026-08-12T01:30:00Z");
    private static final MessageLocalizer MESSAGE_LOCALIZER = (messageKey, args) -> switch (messageKey) {
        case "api.response.success" -> "成功";
        case "memory.algorithm.ebbinghaus" -> "艾宾浩斯记忆曲线";
        case "memory.algorithm.sm2" -> "SM-2 间隔重复算法";
        case "study.item-type.vocabulary-card" -> "医学英语词卡";
        case "memory.algorithm.fsrs" -> "FSRS 自由间隔重复算法";
        case "study.progress.status.learning" -> "学习中";
        default -> messageKey;
    };

    private final InMemoryLearnerStudyProgressRepository progressRepository =
            new InMemoryLearnerStudyProgressRepository();
    private final MemorySchedulingPolicyRegistry memorySchedulingPolicyRegistry =
            new MemorySchedulingPolicyRegistry(java.util.List.of(
                    new EbbinghausMemorySchedulingPolicy(),
                    new Sm2MemorySchedulingPolicy(),
                    new FsrsMemorySchedulingPolicy()
            ));
    private final StudyPracticeController controller = new StudyPracticeController(
            new StudyPracticeApplicationService(
                    new FixedObjectProvider(progressRepository),
                    memorySchedulingPolicyRegistry
            ),
            new MemoryAlgorithmQueryApplicationService(memorySchedulingPolicyRegistry, MESSAGE_LOCALIZER),
            MESSAGE_LOCALIZER
    );

    @Test
    void listsSupportedMemoryAlgorithms() {
        ApiResponse<List<MemoryAlgorithmOption>> response = controller.listSupportedMemoryAlgorithms();

        assertThat(response.code()).isEqualTo("SUCCESS");
        assertThat(response.message()).isEqualTo("成功");
        assertThat(response.data())
                .extracting(MemoryAlgorithmOption::code)
                .containsExactly("ebbinghaus", "sm2", "fsrs");
        assertThat(response.data())
                .extracting(MemoryAlgorithmOption::displayName)
                .containsExactly("艾宾浩斯记忆曲线", "SM-2 间隔重复算法", "FSRS 自由间隔重复算法");
    }

    @Test
    void submitsPracticeAttemptAndReturnsProgressView() {
        SubmitPracticeAttemptRequest request = new SubmitPracticeAttemptRequest(
                1001L,
                2001L,
                "vocabulary_card",
                "fsrs",
                true,
                PracticeFeedback.GOOD,
                BigDecimal.valueOf(100),
                18,
                false,
                PRACTICED_AT
        );

        ApiResponse<LearnerStudyProgressView> response = controller.submitPracticeAttempt(request);

        assertThat(response.code()).isEqualTo("SUCCESS");
        assertThat(response.message()).isEqualTo("成功");
        assertThat(response.data().learnerId()).isEqualTo(1001L);
        assertThat(response.data().studyItemTypeCode()).isEqualTo("vocabulary_card");
        assertThat(response.data().studyItemTypeDisplayName()).isEqualTo("医学英语词卡");
        assertThat(response.data().memoryAlgorithmCode()).isEqualTo("fsrs");
        assertThat(response.data().memoryAlgorithmDisplayName()).isEqualTo("FSRS 自由间隔重复算法");
        assertThat(response.data().statusDisplayName()).isEqualTo("学习中");
        assertThat(response.data().practiceCount()).isEqualTo(1);
        assertThat(response.data().nextReviewAt()).isEqualTo(PRACTICED_AT.plusSeconds(172800));
    }

    private static final class FixedObjectProvider implements ObjectProvider<LearnerStudyProgressRepository> {
        private final LearnerStudyProgressRepository progressRepository;

        private FixedObjectProvider(LearnerStudyProgressRepository progressRepository) {
            this.progressRepository = progressRepository;
        }

        @Override
        public LearnerStudyProgressRepository getObject(Object... args) {
            return progressRepository;
        }

        @Override
        public LearnerStudyProgressRepository getIfAvailable() {
            return progressRepository;
        }

        @Override
        public LearnerStudyProgressRepository getIfUnique() {
            return progressRepository;
        }

        @Override
        public LearnerStudyProgressRepository getObject() {
            return progressRepository;
        }
    }

    private static final class InMemoryLearnerStudyProgressRepository
            implements LearnerStudyProgressRepository {
        private LearnerStudyProgress progress;

        @Override
        public Optional<LearnerStudyProgress> findByLearnerIdAndStudyItem(
                Long learnerId,
                Long studyItemId,
                StudyItemType studyItemType
        ) {
            if (progress == null) {
                return Optional.empty();
            }
            boolean sameProgress = progress.learnerId().equals(learnerId)
                    && progress.studyItemId().equals(studyItemId)
                    && progress.studyItemType() == studyItemType;
            return sameProgress ? Optional.of(progress) : Optional.empty();
        }

        @Override
        public LearnerStudyProgress save(LearnerStudyProgress progress) {
            this.progress = progress;
            return progress;
        }
    }
}
