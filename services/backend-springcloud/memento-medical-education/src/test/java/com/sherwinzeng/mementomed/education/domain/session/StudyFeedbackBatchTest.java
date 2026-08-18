package com.sherwinzeng.mementomed.education.domain.session;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.sherwinzeng.mementomed.education.domain.study.PracticeFeedback;

class StudyFeedbackBatchTest {
    private static final Instant RECEIVED_AT = Instant.parse("2026-08-17T02:00:00Z");

    @Test
    void completesEveryPersistedAttemptThroughTheStateMachine() {
        StudyFeedbackBatch batch = newBatch();

        batch.startProcessing(RECEIVED_AT);
        batch.complete(1, 1, RECEIVED_AT.plusSeconds(1));

        assertThat(batch.status()).isEqualTo(StudyFeedbackBatch.Status.PROCESSED);
        assertThat(batch.acceptedCount()).isEqualTo(1);
        assertThat(batch.duplicateCount()).isEqualTo(1);
        assertThat(batch.processedAt()).isEqualTo(RECEIVED_AT.plusSeconds(1));
    }

    @Test
    void retriesPersistedAnswersAndMovesToDeadLetterWithoutReanswering() {
        StudyFeedbackBatch batch = newBatch();
        Instant failedAt = RECEIVED_AT;

        for (int retry = 1; retry <= 8; retry++) {
            batch.fail(failedAt, "temporary database failure", false);
            if (retry < 8) {
                assertThat(batch.status()).isEqualTo(StudyFeedbackBatch.Status.FAILED);
                failedAt = batch.nextAttemptAt();
                batch.startProcessing(failedAt);
            }
        }

        assertThat(batch.status()).isEqualTo(StudyFeedbackBatch.Status.DEAD_LETTER);
        assertThat(batch.attempts()).hasSize(2);
        batch.replayDeadLetter(failedAt.plusSeconds(1));
        assertThat(batch.status()).isEqualTo(StudyFeedbackBatch.Status.RECEIVED);
        assertThat(batch.retryCount()).isZero();
    }

    @Test
    void acceptsRepeatedItemsWhenTheirPresentationNumbersAdvance() {
        StudyFeedbackBatch batch = StudyFeedbackBatch.receive(
                "batch-1",
                1L,
                "session",
                "hash",
                1L,
                List.of(
                        attempt("attempt-1", "session:0", 1, PracticeFeedback.GOOD),
                        attempt("attempt-2", "session:0", 2, PracticeFeedback.GOOD)
                ),
                RECEIVED_AT
        );

        assertThat(batch.attempts()).hasSize(2);
    }

    @Test
    void rejectsTheSameItemPresentationTwiceInsideOneClientBatch() {
        BufferedStudyFeedback attempt = attempt("attempt-1", "session:0", 1, PracticeFeedback.GOOD);

        assertThatThrownBy(() -> StudyFeedbackBatch.receive(
                "batch-1",
                1L,
                "session",
                "hash",
                1L,
                List.of(attempt, attempt("attempt-2", "session:0", 1, PracticeFeedback.HARD)),
                RECEIVED_AT
        )).isInstanceOf(IllegalArgumentException.class);
    }

    private StudyFeedbackBatch newBatch() {
        return StudyFeedbackBatch.receive(
                "batch-1",
                1L,
                "session",
                "hash",
                1L,
                List.of(
                        attempt("attempt-1", "session:0", 1, PracticeFeedback.GOOD),
                        attempt("attempt-2", "session:1", 1, PracticeFeedback.HARD)
                ),
                RECEIVED_AT
        );
    }

    private BufferedStudyFeedback attempt(
            String attemptId,
            String itemId,
            int presentationNumber,
            PracticeFeedback feedback
    ) {
        return new BufferedStudyFeedback(
                attemptId,
                itemId,
                presentationNumber,
                feedback,
                Duration.ofSeconds(2),
                false
        );
    }
}
