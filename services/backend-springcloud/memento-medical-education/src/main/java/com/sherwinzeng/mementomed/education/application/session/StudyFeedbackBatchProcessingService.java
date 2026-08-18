package com.sherwinzeng.mementomed.education.application.session;

import java.time.Clock;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sherwinzeng.mementomed.common.logging.MementoLogContext;
import com.sherwinzeng.mementomed.education.application.session.runtime.StudySessionRuntime;
import com.sherwinzeng.mementomed.education.domain.session.BufferedStudyFeedback;
import com.sherwinzeng.mementomed.education.domain.session.StudyFeedbackBatch;
import com.sherwinzeng.mementomed.education.domain.session.StudyFeedbackBatchRepository;
import lombok.extern.slf4j.Slf4j;

/**
 * Persists one Redis-accepted feedback event and its audit record in a single transaction.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Service
@Slf4j
public class StudyFeedbackBatchProcessingService {
    private final StudyFeedbackBatchRepository batchRepository;
    private final StudySessionFeedbackBatchApplicationService feedbackApplicationService;
    private final Clock clock;

    public StudyFeedbackBatchProcessingService(
            StudyFeedbackBatchRepository batchRepository,
            StudySessionFeedbackBatchApplicationService feedbackApplicationService,
            Clock clock
    ) {
        this.batchRepository = Objects.requireNonNull(batchRepository, "batchRepository must not be null");
        this.feedbackApplicationService = Objects.requireNonNull(
                feedbackApplicationService,
                "feedbackApplicationService must not be null"
        );
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    @Transactional
    public void persist(StudySessionRuntime.FeedbackAcceptance acceptance) {
        StudyFeedbackBatch batch = batchRepository.findByIdForUpdate(acceptance.batchId()).orElse(null);
        if (batch == null) {
            List<BufferedStudyFeedback> attempts = acceptance.attempts().stream()
                    .map(attempt -> new BufferedStudyFeedback(
                            attempt.attemptId(),
                            attempt.itemId(),
                            attempt.presentationNumber(),
                            attempt.feedback(),
                            attempt.responseDuration(),
                            attempt.hintUsed()
                    ))
                    .toList();
            batch = batchRepository.insertIfAbsent(StudyFeedbackBatch.receive(
                    acceptance.batchId(),
                    acceptance.learnerId(),
                    acceptance.sessionId(),
                    acceptance.requestHash(),
                    acceptance.clientExpectedVersion(),
                    attempts,
                    acceptance.receivedAt()
            ));
        }
        if (batch.status() == StudyFeedbackBatch.Status.PROCESSED) {
            return;
        }
        if (!batch.readyAt(clock.instant())) {
            throw new IllegalStateException("Feedback batch is not ready for delayed persistence");
        }
        batch.startProcessing(clock.instant());
        FeedbackBatchResult result = feedbackApplicationService.submit(new SubmitFeedbackBatchCommand(
                acceptance.learnerId(),
                acceptance.sessionId(),
                acceptance.batchId(),
                acceptance.clientExpectedVersion(),
                acceptance.attempts()
        ));
        batch.complete(result.acceptedCount(), result.duplicateCount(), clock.instant());
        batchRepository.save(batch);
        log.info(
                "{} Redis feedback batch persisted: batchId={}, learnerId={}, accepted={}, duplicateOrSuperseded={}",
                MementoLogContext.LOG_TITLE,
                batch.batchId(),
                batch.learnerId(),
                batch.acceptedCount(),
                batch.duplicateCount()
        );
    }
}
