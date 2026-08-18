package com.sherwinzeng.mementomed.education.domain.session;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.sherwinzeng.mementomed.education.domain.study.PracticeFeedback;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalDepartment;

class StudySessionTest {
    @Test
    void incrementsVersionOncePerAcceptedBatchAndCompletesTheSession() {
        Instant createdAt = Instant.parse("2026-08-17T07:00:00Z");
        StudySessionItem item = StudySessionItem.pending(
                "session",
                0,
                1L,
                MedicalDepartment.CARDIOVASCULAR_MEDICINE,
                StudySessionItem.Source.NEW
        );
        StudySession session = StudySession.create(
                "session",
                1L,
                LocalDate.of(2026, 8, 17),
                1L,
                1,
                50,
                0,
                List.of(item),
                createdAt
        );
        InSessionLearningPolicy policy = new InSessionLearningPolicy();
        for (int presentation = 1; presentation <= 4; presentation++) {
            item.recordPresentation(
                    "attempt-" + presentation,
                    presentation,
                    PracticeFeedback.GOOD,
                    Duration.ofSeconds(2),
                    false,
                    createdAt.plusSeconds(presentation),
                    50,
                    policy
            );
        }

        session.recordAcceptedBatch(1, createdAt.plusSeconds(1));
        session.recordAcceptedBatch(0, createdAt.plusSeconds(2));

        assertThat(session.sessionVersion()).isEqualTo(2);
        assertThat(session.status()).isEqualTo(StudySession.Status.COMPLETED);
        assertThat(session.completedAt()).isEqualTo(createdAt.plusSeconds(1));
    }
}
