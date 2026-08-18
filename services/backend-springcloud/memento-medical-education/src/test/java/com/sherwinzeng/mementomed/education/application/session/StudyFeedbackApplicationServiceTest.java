package com.sherwinzeng.mementomed.education.application.session;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.junit.jupiter.api.Test;

import com.sherwinzeng.mementomed.education.application.common.EducationConflictException;
import com.sherwinzeng.mementomed.education.domain.session.DepartmentStudyHistory;
import com.sherwinzeng.mementomed.education.domain.session.StudyFeedbackBatch;
import com.sherwinzeng.mementomed.education.domain.session.StudyFeedbackBatchRepository;
import com.sherwinzeng.mementomed.education.domain.session.StudySession;
import com.sherwinzeng.mementomed.education.domain.session.StudySessionItem;
import com.sherwinzeng.mementomed.education.domain.session.StudySessionRepository;
import com.sherwinzeng.mementomed.education.domain.study.PracticeFeedback;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalDepartment;

class StudyFeedbackApplicationServiceTest {
    private static final Instant NOW = Instant.parse("2026-08-17T05:00:00Z");
    private final InMemorySessionRepository sessionRepository = new InMemorySessionRepository();
    private final InMemoryBatchRepository batchRepository = new InMemoryBatchRepository();
    private final InMemoryStudySessionRuntime runtime = new InMemoryStudySessionRuntime();
    private final StudyFeedbackApplicationService applicationService =
            new StudyFeedbackApplicationService(
                    sessionRepository,
                    batchRepository,
                    runtime,
                    new com.sherwinzeng.mementomed.education.domain.session.InSessionLearningPolicy(),
                    Clock.fixed(NOW, ZoneOffset.UTC)
            );

    @Test
    void atomicallyAcceptsFiftyConcurrentUserBatchesIntoRuntime() {
        for (long learnerId = 1; learnerId <= 50; learnerId++) {
            sessionRepository.save(session(learnerId));
        }
        ExecutorService executor = Executors.newFixedThreadPool(10);
        List<CompletableFuture<StudyFeedbackBatchReceipt>> futures = new ArrayList<>();
        try {
            for (long learnerId = 1; learnerId <= 50; learnerId++) {
                long currentLearnerId = learnerId;
                futures.add(CompletableFuture.supplyAsync(
                        () -> applicationService.receive(command(currentLearnerId, PracticeFeedback.GOOD)),
                        executor
                ));
            }
            CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new)).join();
        } finally {
            executor.shutdownNow();
        }

        assertThat(futures).extracting(future -> future.join().status()).containsOnly("SERVER_ACCEPTED");
        assertThat(batchRepository.storage).isEmpty();
    }

    @Test
    void returnsOriginalReceiptForAnIdenticalNetworkRetry() {
        sessionRepository.save(session(1L));
        SubmitFeedbackBatchCommand command = command(1L, PracticeFeedback.GOOD);

        StudyFeedbackBatchReceipt first = applicationService.receive(command);
        StudyFeedbackBatchReceipt retry = applicationService.receive(command);

        assertThat(retry).isEqualTo(first);
        assertThat(batchRepository.storage).isEmpty();
    }

    @Test
    void rejectsBatchIdReuseWithDifferentAnswerContent() {
        sessionRepository.save(session(1L));
        applicationService.receive(command(1L, PracticeFeedback.GOOD));

        assertThatThrownBy(() -> applicationService.receive(command(1L, PracticeFeedback.AGAIN)))
                .isInstanceOf(EducationConflictException.class);
    }

    private SubmitFeedbackBatchCommand command(Long learnerId, PracticeFeedback feedback) {
        String sessionId = "session-" + learnerId;
        return new SubmitFeedbackBatchCommand(
                learnerId,
                sessionId,
                "batch-" + learnerId,
                1L,
                List.of(new FeedbackAttemptCommand(
                        "attempt-" + learnerId,
                        sessionId + ":0",
                        1,
                        feedback,
                        Duration.ofSeconds(2),
                        false
                ))
        );
    }

    private StudySession session(Long learnerId) {
        String sessionId = "session-" + learnerId;
        return StudySession.create(
                sessionId,
                learnerId,
                LocalDate.of(2026, 8, 17),
                1L,
                1,
                50,
                0,
                List.of(StudySessionItem.pending(
                        sessionId,
                        0,
                        learnerId,
                        MedicalDepartment.CARDIOVASCULAR_MEDICINE,
                        StudySessionItem.Source.NEW
                )),
                NOW
        );
    }

    private static final class InMemoryBatchRepository implements StudyFeedbackBatchRepository {
        private final Map<String, StudyFeedbackBatch> storage = new ConcurrentHashMap<>();

        @Override
        public Optional<StudyFeedbackBatch> findByIdAndLearnerId(String batchId, Long learnerId) {
            return Optional.ofNullable(storage.get(batchId)).filter(batch -> batch.learnerId().equals(learnerId));
        }

        @Override
        public Optional<StudyFeedbackBatch> findByIdForUpdate(String batchId) {
            return Optional.ofNullable(storage.get(batchId));
        }

        @Override
        public List<String> findProcessedBefore(Instant processedBefore, int limit) {
            return storage.values().stream()
                    .filter(batch -> batch.status() == StudyFeedbackBatch.Status.PROCESSED)
                    .filter(batch -> batch.processedAt().isBefore(processedBefore))
                    .limit(limit)
                    .map(StudyFeedbackBatch::batchId)
                    .toList();
        }

        @Override
        public StudyFeedbackBatch insertIfAbsent(StudyFeedbackBatch batch) {
            return storage.computeIfAbsent(batch.batchId(), ignored -> batch);
        }

        @Override
        public StudyFeedbackBatch save(StudyFeedbackBatch batch) {
            storage.put(batch.batchId(), batch);
            return batch;
        }

        @Override
        public void deletePermanently(String batchId) {
            storage.remove(batchId);
        }
    }

    private static final class InMemorySessionRepository implements StudySessionRepository {
        private final Map<String, StudySession> storage = new ConcurrentHashMap<>();

        @Override
        public Optional<StudySession> findByLearnerIdAndStudyDate(Long learnerId, LocalDate studyDate) {
            return storage.values().stream()
                    .filter(session -> session.learnerId().equals(learnerId) && session.studyDate().equals(studyDate))
                    .findFirst();
        }

        @Override
        public Optional<StudySession> findBySessionIdAndLearnerId(String sessionId, Long learnerId) {
            return Optional.ofNullable(storage.get(sessionId))
                    .filter(session -> session.learnerId().equals(learnerId));
        }

        @Override
        public boolean existsBySessionIdAndLearnerId(String sessionId, Long learnerId) {
            return findBySessionIdAndLearnerId(sessionId, learnerId).isPresent();
        }

        @Override
        public Optional<StudySession> findBySessionIdAndLearnerIdForUpdate(String sessionId, Long learnerId) {
            return findBySessionIdAndLearnerId(sessionId, learnerId);
        }

        @Override
        public List<StudySessionItem> findItemsAfterPosition(String sessionId, int afterPosition, int limit) {
            return storage.get(sessionId).items().stream()
                    .filter(item -> item.position() > afterPosition)
                    .limit(limit)
                    .toList();
        }

        @Override
        public Map<MedicalDepartment, DepartmentStudyHistory> findDepartmentHistory(
                Long learnerId,
                LocalDate sinceDate,
                LocalDate beforeDate
        ) {
            return Map.of();
        }

        @Override
        public StudySession save(StudySession session) {
            storage.put(session.sessionId(), session);
            return session;
        }
    }
}
