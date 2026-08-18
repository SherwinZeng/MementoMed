package com.sherwinzeng.mementomed.education.domain.session;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.Test;

import com.sherwinzeng.mementomed.education.domain.study.PracticeFeedback;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalDepartment;

class StudySessionItemTest {
    private final InSessionLearningPolicy policy = new InSessionLearningPolicy();

    @Test
    void graduatesANewCardOnlyAfterFourSuccessfulRecallSteps() {
        StudySessionItem item = StudySessionItem.pending(
                "session",
                0,
                10L,
                MedicalDepartment.CARDIOVASCULAR_MEDICINE,
                StudySessionItem.Source.NEW
        );
        Instant answeredAt = Instant.parse("2026-08-17T03:00:00Z");

        for (int presentation = 1; presentation <= 3; presentation++) {
            StudySessionItem.PresentationResult result = answer(
                    item,
                    "attempt-" + presentation,
                    presentation,
                    PracticeFeedback.GOOD,
                    answeredAt.plusSeconds(presentation)
            );
            assertThat(result.graduated()).isFalse();
            assertThat(result.reinsertAfterCards()).isBetween(20, 50);
            assertThat(item.status()).isEqualTo(StudySessionItem.Status.LEARNING);
        }

        StudySessionItem.PresentationResult result = answer(
                item,
                "attempt-4",
                4,
                PracticeFeedback.GOOD,
                answeredAt.plusSeconds(4)
        );

        assertThat(result.graduated()).isTrue();
        assertThat(item.status()).isEqualTo(StudySessionItem.Status.COMPLETED);
        assertThat(item.learningStep()).isEqualTo(4);
        assertThat(item.presentationCount()).isEqualTo(4);
    }

    @Test
    void resetsTheLearningStepAfterForgettingAndRejectsOutOfOrderFeedback() {
        StudySessionItem item = StudySessionItem.pending(
                "session",
                0,
                10L,
                MedicalDepartment.CARDIOVASCULAR_MEDICINE,
                StudySessionItem.Source.NEW
        );
        Instant answeredAt = Instant.parse("2026-08-17T03:00:00Z");
        answer(item, "attempt-1", 1, PracticeFeedback.GOOD, answeredAt);
        answer(item, "attempt-2", 2, PracticeFeedback.GOOD, answeredAt.plusSeconds(1));
        StudySessionItem.PresentationResult forgotten = answer(
                item,
                "attempt-3",
                3,
                PracticeFeedback.AGAIN,
                answeredAt.plusSeconds(2)
        );

        assertThat(forgotten.learningStep()).isZero();
        assertThat(item.feedback()).isEqualTo(PracticeFeedback.AGAIN);
        assertThat(org.assertj.core.api.Assertions.catchThrowable(() -> answer(
                item,
                "attempt-5",
                5,
                PracticeFeedback.GOOD,
                answeredAt.plusSeconds(3)
        ))).isInstanceOf(IllegalStateException.class);

        StudySessionItem.PresentationResult graduated = null;
        for (int presentation = 4; presentation <= 7; presentation++) {
            graduated = answer(
                    item,
                    "attempt-" + presentation,
                    presentation,
                    PracticeFeedback.GOOD,
                    answeredAt.plusSeconds(presentation)
            );
        }
        assertThat(graduated).isNotNull();
        assertThat(graduated.graduated()).isTrue();
        assertThat(graduated.schedulingFeedback()).isEqualTo(PracticeFeedback.AGAIN);
    }

    @Test
    void treatsTheLatestNetworkRetryAsDuplicate() {
        StudySessionItem item = StudySessionItem.pending(
                "session",
                0,
                10L,
                MedicalDepartment.CARDIOVASCULAR_MEDICINE,
                StudySessionItem.Source.NEW
        );
        Instant answeredAt = Instant.parse("2026-08-17T03:00:00Z");
        answer(item, "attempt-1", 1, PracticeFeedback.GOOD, answeredAt);

        StudySessionItem.PresentationResult duplicate = answer(
                item,
                "attempt-1",
                1,
                PracticeFeedback.GOOD,
                answeredAt
        );

        assertThat(duplicate.outcome()).isEqualTo(StudySessionItem.PresentationOutcome.DUPLICATE);
        assertThat(item.presentationCount()).isEqualTo(1);
    }

    private StudySessionItem.PresentationResult answer(
            StudySessionItem item,
            String attemptId,
            int presentationNumber,
            PracticeFeedback feedback,
            Instant answeredAt
    ) {
        return item.recordPresentation(
                attemptId,
                presentationNumber,
                feedback,
                Duration.ofSeconds(2),
                false,
                answeredAt,
                50,
                policy
        );
    }
}
