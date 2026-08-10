package com.sherwinzeng.mementomed.education.domain.memory;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.Test;

import com.sherwinzeng.mementomed.education.domain.study.LearnerStudyProgress;
import com.sherwinzeng.mementomed.education.domain.study.PracticeFeedback;
import com.sherwinzeng.mementomed.education.domain.study.PracticePerformance;
import com.sherwinzeng.mementomed.education.domain.study.StudyItemType;

class MemorySchedulingPolicyTest {
    private static final Instant PRACTICED_AT = Instant.parse("2026-08-10T08:00:00Z");

    @Test
    void ebbinghausSchedulesFirstSuccessfulReviewAfterInitialShortInterval() {
        LearnerStudyProgress progress = newProgress(MemoryAlgorithmCode.EBBINGHAUS);
        PracticePerformance performance = PracticePerformance.binary(
                true,
                PracticeFeedback.GOOD,
                Duration.ofSeconds(18),
                false,
                PRACTICED_AT
        );

        ReviewSchedule schedule = new EbbinghausMemorySchedulingPolicy().schedule(progress, performance);

        assertThat(schedule.nextReviewAt()).isEqualTo(PRACTICED_AT.plus(Duration.ofMinutes(20)));
        assertThat(schedule.masteryLevel()).isGreaterThan(BigDecimal.ZERO);
        assertThat(schedule.memoryStrength()).isGreaterThan(BigDecimal.ZERO);
        assertThat(schedule.algorithmStateJson()).contains("\"algorithm\":\"ebbinghaus\"", "\"stage\":0");
    }

    @Test
    void sm2SchedulesFirstSuccessfulReviewAfterOneDay() {
        LearnerStudyProgress progress = newProgress(MemoryAlgorithmCode.SM2);
        PracticePerformance performance = PracticePerformance.binary(
                true,
                PracticeFeedback.GOOD,
                Duration.ofSeconds(18),
                false,
                PRACTICED_AT
        );

        ReviewSchedule schedule = new Sm2MemorySchedulingPolicy().schedule(progress, performance);

        assertThat(schedule.nextReviewAt()).isEqualTo(PRACTICED_AT.plus(Duration.ofDays(1)));
        assertThat(schedule.algorithmStateJson()).contains(
                "\"algorithm\":\"sm2\"",
                "\"repetition\":1",
                "\"intervalDays\":1"
        );
    }

    @Test
    void fsrsSchedulesFirstSuccessfulReviewFromInitialStability() {
        LearnerStudyProgress progress = newProgress(MemoryAlgorithmCode.FSRS);
        PracticePerformance performance = PracticePerformance.binary(
                true,
                PracticeFeedback.GOOD,
                Duration.ofSeconds(18),
                false,
                PRACTICED_AT
        );

        ReviewSchedule schedule = new FsrsMemorySchedulingPolicy().schedule(progress, performance);

        assertThat(schedule.nextReviewAt()).isEqualTo(PRACTICED_AT.plus(Duration.ofDays(2)));
        assertThat(schedule.masteryLevel()).isGreaterThan(BigDecimal.ZERO);
        assertThat(schedule.memoryStrength()).isGreaterThan(BigDecimal.ZERO);
        assertThat(schedule.algorithmStateJson()).contains(
                "\"algorithm\":\"fsrs\"",
                "\"version\":\"fsrs-6\"",
                "\"intervalDays\":2",
                "\"lastRating\":3"
        );
    }

    @Test
    void fsrsFailedRecallUsesRelearningInterval() {
        LearnerStudyProgress progress = newProgress(MemoryAlgorithmCode.FSRS);
        PracticePerformance performance = PracticePerformance.binary(
                false,
                PracticeFeedback.AGAIN,
                Duration.ofSeconds(25),
                true,
                PRACTICED_AT
        );

        ReviewSchedule schedule = new FsrsMemorySchedulingPolicy().schedule(progress, performance);

        assertThat(schedule.nextReviewAt()).isEqualTo(PRACTICED_AT.plus(Duration.ofMinutes(10)));
        assertThat(schedule.algorithmStateJson()).contains(
                "\"algorithm\":\"fsrs\"",
                "\"intervalDays\":0",
                "\"lastRating\":1"
        );
    }

    @Test
    void failedRecallSchedulesSoonAndCountsAsLapseWhenApplied() {
        LearnerStudyProgress progress = newProgress(MemoryAlgorithmCode.EBBINGHAUS);
        PracticePerformance performance = PracticePerformance.binary(
                false,
                PracticeFeedback.AGAIN,
                Duration.ofSeconds(30),
                true,
                PRACTICED_AT
        );

        ReviewSchedule schedule = new EbbinghausMemorySchedulingPolicy().schedule(progress, performance);
        schedule.applyTo(progress, performance);

        assertThat(schedule.nextReviewAt()).isEqualTo(PRACTICED_AT.plus(Duration.ofMinutes(5)));
        assertThat(progress.lapseCount()).isEqualTo(1);
        assertThat(progress.practiceCount()).isEqualTo(1);
        assertThat(progress.status()).isEqualTo(LearnerStudyProgress.Status.LEARNING);
    }

    @Test
    void samePerformanceProducesDifferentIntervalsForDifferentAlgorithms() {
        PracticePerformance performance = PracticePerformance.binary(
                true,
                PracticeFeedback.GOOD,
                Duration.ofSeconds(18),
                false,
                PRACTICED_AT
        );

        ReviewSchedule ebbinghausSchedule = new EbbinghausMemorySchedulingPolicy().schedule(
                newProgress(MemoryAlgorithmCode.EBBINGHAUS),
                performance
        );
        ReviewSchedule sm2Schedule = new Sm2MemorySchedulingPolicy().schedule(
                newProgress(MemoryAlgorithmCode.SM2),
                performance
        );
        ReviewSchedule fsrsSchedule = new FsrsMemorySchedulingPolicy().schedule(
                newProgress(MemoryAlgorithmCode.FSRS),
                performance
        );

        assertThat(ebbinghausSchedule.nextReviewAt()).isNotEqualTo(sm2Schedule.nextReviewAt());
        assertThat(fsrsSchedule.nextReviewAt()).isNotEqualTo(ebbinghausSchedule.nextReviewAt());
        assertThat(fsrsSchedule.nextReviewAt()).isNotEqualTo(sm2Schedule.nextReviewAt());
    }

    private LearnerStudyProgress newProgress(MemoryAlgorithmCode algorithmCode) {
        return LearnerStudyProgress.createNew(
                1001L,
                2001L,
                StudyItemType.VOCABULARY_CARD,
                algorithmCode.code(),
                PRACTICED_AT
        );
    }
}
