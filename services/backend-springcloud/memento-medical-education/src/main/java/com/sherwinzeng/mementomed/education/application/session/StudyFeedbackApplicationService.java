package com.sherwinzeng.mementomed.education.application.session;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.stereotype.Service;

import com.sherwinzeng.mementomed.common.logging.MementoLogContext;
import com.sherwinzeng.mementomed.education.application.common.EducationConflictException;
import com.sherwinzeng.mementomed.education.application.common.EducationNotFoundException;
import com.sherwinzeng.mementomed.education.application.session.runtime.StudySessionRuntime;
import com.sherwinzeng.mementomed.education.application.session.runtime.StudySessionRuntime.Transition;
import com.sherwinzeng.mementomed.education.application.session.runtime.StudySessionRuntimeCacheMissException;
import com.sherwinzeng.mementomed.education.domain.session.InSessionLearningPolicy;
import com.sherwinzeng.mementomed.education.domain.session.StudyFeedbackBatchRepository;
import com.sherwinzeng.mementomed.education.domain.session.StudySession;
import com.sherwinzeng.mementomed.education.domain.session.StudySessionItem;
import com.sherwinzeng.mementomed.education.domain.session.StudySessionRepository;
import lombok.extern.slf4j.Slf4j;

/**
 * Accepts buffered feedback into the active Redis runtime before delayed MySQL persistence.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Service
@Slf4j
public class StudyFeedbackApplicationService {
    private final StudySessionRepository sessionRepository;
    private final StudyFeedbackBatchRepository batchRepository;
    private final StudySessionRuntime runtime;
    private final InSessionLearningPolicy learningPolicy;
    private final Clock clock;

    public StudyFeedbackApplicationService(
            StudySessionRepository sessionRepository,
            StudyFeedbackBatchRepository batchRepository,
            StudySessionRuntime runtime,
            InSessionLearningPolicy learningPolicy,
            Clock clock
    ) {
        this.sessionRepository = Objects.requireNonNull(sessionRepository, "sessionRepository must not be null");
        this.batchRepository = Objects.requireNonNull(batchRepository, "batchRepository must not be null");
        this.runtime = Objects.requireNonNull(runtime, "runtime must not be null");
        this.learningPolicy = Objects.requireNonNull(learningPolicy, "learningPolicy must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public StudyFeedbackBatchReceipt receive(SubmitFeedbackBatchCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        StudySession session = requireSession(command.learnerId(), command.sessionId());
        Instant receivedAt = clock.instant();
        StudySessionRuntime.SessionSnapshot snapshot = loadRuntime(session, command);
        StudySessionRuntime.BatchReceipt receipt = runtime.accept(new StudySessionRuntime.FeedbackAcceptance(
                command.batchId(),
                command.learnerId(),
                command.sessionId(),
                requestHash(command),
                snapshot.sessionVersion(),
                command.expectedSessionVersion(),
                receivedAt,
                command.attempts(),
                transitions(command, snapshot, receivedAt)
        ));
        log.info(
                "{} feedback batch accepted by Redis: batchId={}, learnerId={}, sessionId={}, attempts={}, "
                        + "accepted={}, duplicates={}, acceptedVersion={}, persistedVersion={}",
                MementoLogContext.LOG_TITLE,
                receipt.batchId(),
                command.learnerId(),
                receipt.sessionId(),
                receipt.attemptCount(),
                receipt.acceptedCount(),
                receipt.duplicateCount(),
                receipt.acceptedVersion(),
                receipt.persistedVersion()
        );
        return StudyFeedbackBatchReceipt.from(receipt);
    }

    public StudyFeedbackBatchReceipt find(Long learnerId, String sessionId, String batchId) {
        return runtime.findBatch(learnerId, sessionId, batchId)
                .map(StudyFeedbackBatchReceipt::from)
                .orElseGet(() -> batchRepository.findByIdAndLearnerId(batchId, learnerId)
                        .filter(candidate -> candidate.sessionId().equals(sessionId))
                        .map(StudyFeedbackBatchReceipt::from)
                        .orElseThrow(() -> new EducationNotFoundException("Study feedback batch does not exist")));
    }

    private StudySession requireSession(Long learnerId, String sessionId) {
        return sessionRepository.findBySessionIdAndLearnerId(sessionId, learnerId)
                .orElseThrow(() -> new EducationNotFoundException("Study session does not exist"));
    }

    private StudySessionRuntime.SessionSnapshot loadRuntime(
            StudySession session,
            SubmitFeedbackBatchCommand command
    ) {
        List<String> itemIds = command.attempts().stream().map(FeedbackAttemptCommand::itemId).distinct().toList();
        try {
            return runtime.load(command.learnerId(), command.sessionId(), itemIds);
        } catch (StudySessionRuntimeCacheMissException ex) {
            runtime.initialize(session);
            return runtime.load(command.learnerId(), command.sessionId(), itemIds);
        }
    }

    private List<Transition> transitions(
            SubmitFeedbackBatchCommand command,
            StudySessionRuntime.SessionSnapshot snapshot,
            Instant answeredAt
    ) {
        Map<String, StudySessionItem> mutableItems = new LinkedHashMap<>();
        snapshot.items().forEach((itemId, item) -> mutableItems.put(itemId, item.toDomain()));
        List<Transition> transitions = new ArrayList<>(command.attempts().size());
        for (FeedbackAttemptCommand attempt : command.attempts()) {
            StudySessionItem item = mutableItems.get(attempt.itemId());
            if (item == null) {
                throw new EducationNotFoundException("Study feedback item does not exist");
            }
            int expectedPresentationCount = item.presentationCount();
            StudySessionItem.PresentationResult result;
            try {
                result = item.recordPresentation(
                        attempt.attemptId(),
                        attempt.presentationNumber(),
                        attempt.feedback(),
                        attempt.responseDuration(),
                        attempt.hintUsed(),
                        answeredAt,
                        snapshot.totalItemCount(),
                        learningPolicy
                );
            } catch (IllegalStateException ex) {
                throw new EducationConflictException(ex.getMessage());
            }
            boolean accepted = result.outcome() == StudySessionItem.PresentationOutcome.ACCEPTED;
            transitions.add(new Transition(
                    attempt.attemptId(),
                    attempt.itemId(),
                    expectedPresentationCount,
                    item.presentationCount(),
                    result.learningStep(),
                    result.requiredLearningSteps(),
                    result.reinsertAfterCards(),
                    item.status(),
                    attempt.feedback(),
                    result.schedulingFeedback(),
                    attempt.responseDuration().toMillis(),
                    attempt.hintUsed(),
                    answeredAt,
                    item.completedAt(),
                    accepted,
                    result.graduated()
            ));
        }
        return List.copyOf(transitions);
    }

    private String requestHash(SubmitFeedbackBatchCommand command) {
        StringBuilder canonical = new StringBuilder()
                .append(command.sessionId()).append('|')
                .append(command.expectedSessionVersion()).append('|');
        for (FeedbackAttemptCommand attempt : command.attempts()) {
            canonical.append(attempt.attemptId()).append(':')
                    .append(attempt.itemId()).append(':')
                    .append(attempt.presentationNumber()).append(':')
                    .append(attempt.feedback().name()).append(':')
                    .append(attempt.responseDuration().toMillis()).append(':')
                    .append(attempt.hintUsed()).append('|');
        }
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(canonical.toString().getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is unavailable", ex);
        }
    }
}
