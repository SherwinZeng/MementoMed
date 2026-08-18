package com.sherwinzeng.mementomed.education.application.session;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sherwinzeng.mementomed.common.logging.MementoLogContext;
import com.sherwinzeng.mementomed.education.application.common.EducationConflictException;
import com.sherwinzeng.mementomed.education.application.common.EducationNotFoundException;
import com.sherwinzeng.mementomed.education.application.practice.StudyPracticeApplicationService;
import com.sherwinzeng.mementomed.education.application.practice.SubmitPracticeAttemptCommand;
import com.sherwinzeng.mementomed.education.domain.plan.LearnerStudyPlan;
import com.sherwinzeng.mementomed.education.domain.plan.LearnerStudyPlanRepository;
import com.sherwinzeng.mementomed.education.domain.session.InSessionLearningPolicy;
import com.sherwinzeng.mementomed.education.domain.session.StudySession;
import com.sherwinzeng.mementomed.education.domain.session.StudySessionItem;
import com.sherwinzeng.mementomed.education.domain.session.StudySessionRepository;
import com.sherwinzeng.mementomed.education.domain.study.LearnerStudyProgress;
import com.sherwinzeng.mementomed.education.domain.study.LearnerStudyProgressRepository;
import com.sherwinzeng.mementomed.education.domain.study.PracticeFeedback;
import com.sherwinzeng.mementomed.education.domain.study.StudyItemType;
import lombok.extern.slf4j.Slf4j;

/**
 * Atomically merges buffered study feedback while protecting against retries and concurrent devices.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Service
@Slf4j
public class StudySessionFeedbackBatchApplicationService {
    private final StudyPracticeApplicationService practiceApplicationService;
    private final LearnerStudyPlanRepository studyPlanRepository;
    private final LearnerStudyProgressRepository progressRepository;
    private final StudySessionRepository sessionRepository;
    private final Clock clock;
    private final InSessionLearningPolicy learningPolicy = new InSessionLearningPolicy();

    public StudySessionFeedbackBatchApplicationService(
            StudyPracticeApplicationService practiceApplicationService,
            LearnerStudyPlanRepository studyPlanRepository,
            LearnerStudyProgressRepository progressRepository,
            StudySessionRepository sessionRepository,
            Clock clock
    ) {
        this.practiceApplicationService = Objects.requireNonNull(
                practiceApplicationService,
                "practiceApplicationService must not be null"
        );
        this.studyPlanRepository = Objects.requireNonNull(studyPlanRepository, "studyPlanRepository must not be null");
        this.progressRepository = Objects.requireNonNull(progressRepository, "progressRepository must not be null");
        this.sessionRepository = Objects.requireNonNull(sessionRepository, "sessionRepository must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    @Transactional
    public FeedbackBatchResult submit(SubmitFeedbackBatchCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        LearnerStudyPlan studyPlan = studyPlanRepository.findByLearnerIdForUpdate(command.learnerId())
                .orElseThrow(() -> new EducationNotFoundException("Study plan does not exist"));
        StudySession session = sessionRepository.findBySessionIdAndLearnerIdForUpdate(
                        command.sessionId(),
                        command.learnerId()
                ).orElseThrow(() -> new EducationNotFoundException("Study session does not exist"));
        log.info(
                "{} study_feedback_batch_started learnerId={} sessionId={} batchId={} attempts={} expectedVersion={} actualVersion={}",
                MementoLogContext.LOG_TITLE,
                command.learnerId(),
                command.sessionId(),
                command.batchId(),
                command.attempts().size(),
                command.expectedSessionVersion(),
                session.sessionVersion()
        );
        Instant acceptedAt = clock.instant();
        List<FeedbackAttemptResult> results = new ArrayList<>(command.attempts().size());
        int acceptedCount = 0;
        int duplicateCount = 0;
        for (FeedbackAttemptCommand attempt : command.attempts()) {
            StudySessionItem item = requireAttemptTarget(session, attempt);
            StudySessionItem.PresentationResult presentation = item.recordPresentation(
                    attempt.attemptId(),
                    attempt.presentationNumber(),
                    attempt.feedback(),
                    attempt.responseDuration(),
                    attempt.hintUsed(),
                    acceptedAt,
                    session.items().size(),
                    learningPolicy
            );
            if (presentation.outcome() != StudySessionItem.PresentationOutcome.ACCEPTED) {
                results.add(existingResult(
                        attempt,
                        item,
                        command.learnerId(),
                        presentation.outcome().name(),
                        presentation
                ));
                duplicateCount++;
                log.debug(
                        "{} study_feedback_presentation_ignored learnerId={} sessionId={} itemId={} presentation={} outcome={}",
                        MementoLogContext.LOG_TITLE,
                        command.learnerId(),
                        command.sessionId(),
                        item.itemId(),
                        attempt.presentationNumber(),
                        presentation.outcome()
                );
                continue;
            }

            LearnerStudyProgress progress = null;
            if (presentation.graduated()) {
                progress = practiceApplicationService.submitPracticeAttempt(
                        toPracticeCommand(
                                command.learnerId(),
                                studyPlan,
                                item,
                                attempt,
                                presentation.schedulingFeedback(),
                                acceptedAt
                        )
                );
            }
            results.add(toResult(
                    attempt,
                    item,
                    progress,
                    presentation.graduated() ? "GRADUATED" : "LEARNING",
                    presentation
            ));
            acceptedCount++;
            log.debug(
                    "{} study_feedback_presentation_applied learnerId={} sessionId={} itemId={} presentation={} feedback={} learningStep={} graduated={} reinsertAfterCards={}",
                    MementoLogContext.LOG_TITLE,
                    command.learnerId(),
                    command.sessionId(),
                    item.itemId(),
                    attempt.presentationNumber(),
                    attempt.feedback(),
                    presentation.learningStep(),
                    presentation.graduated(),
                    presentation.reinsertAfterCards()
            );
        }
        session.recordAcceptedBatch(acceptedCount, acceptedAt);
        FeedbackBatchResult result = new FeedbackBatchResult(
                command.batchId(),
                sessionRepository.save(session),
                acceptedCount,
                duplicateCount,
                results
        );
        log.info(
                "{} study_feedback_batch_finished learnerId={} sessionId={} batchId={} accepted={} duplicateOrSuperseded={} sessionVersion={} sessionStatus={}",
                MementoLogContext.LOG_TITLE,
                command.learnerId(),
                command.sessionId(),
                command.batchId(),
                acceptedCount,
                duplicateCount,
                result.session().sessionVersion(),
                result.session().status()
        );
        return result;
    }

    private StudySessionItem requireAttemptTarget(StudySession session, FeedbackAttemptCommand attempt) {
        StudySessionItem item;
        try {
            item = session.requireItem(attempt.itemId());
        } catch (IllegalArgumentException ex) {
            throw new EducationConflictException("Feedback item is not part of the persisted study session");
        }
        for (StudySessionItem candidate : session.items()) {
            if (attempt.attemptId().equals(candidate.attemptId()) && !candidate.itemId().equals(item.itemId())) {
                throw new EducationConflictException("attemptId has already been used for another study item");
            }
        }
        return item;
    }

    private FeedbackAttemptResult existingResult(
            FeedbackAttemptCommand attempt,
            StudySessionItem item,
            Long learnerId,
            String outcome,
            StudySessionItem.PresentationResult presentation
    ) {
        LearnerStudyProgress progress = item.status() == StudySessionItem.Status.COMPLETED
                ? progressRepository.findByLearnerIdAndStudyItem(
                                learnerId,
                                item.termId(),
                                StudyItemType.VOCABULARY_CARD
                        ).orElseThrow(() -> new IllegalStateException("Completed session item has no study progress"))
                : null;
        return toResult(attempt, item, progress, outcome, presentation);
    }

    private SubmitPracticeAttemptCommand toPracticeCommand(
            Long learnerId,
            LearnerStudyPlan studyPlan,
            StudySessionItem item,
            FeedbackAttemptCommand attempt,
            PracticeFeedback schedulingFeedback,
            Instant practicedAt
    ) {
        return new SubmitPracticeAttemptCommand(
                learnerId,
                item.termId(),
                StudyItemType.VOCABULARY_CARD,
                studyPlan.memoryAlgorithm().code(),
                schedulingFeedback != PracticeFeedback.AGAIN,
                schedulingFeedback,
                score(schedulingFeedback),
                attempt.responseDuration(),
                attempt.hintUsed(),
                practicedAt
        );
    }

    private FeedbackAttemptResult toResult(
            FeedbackAttemptCommand attempt,
            StudySessionItem item,
            LearnerStudyProgress progress,
            String outcome,
            StudySessionItem.PresentationResult presentation
    ) {
        return new FeedbackAttemptResult(
                attempt.attemptId(),
                item.itemId(),
                item.termId(),
                outcome,
                item.presentationCount(),
                presentation.learningStep(),
                presentation.requiredLearningSteps(),
                presentation.reinsertAfterCards(),
                progress == null ? null : progress.nextReviewAt(),
                progress == null ? 0 : progress.practiceCount(),
                progress == null ? 0 : progress.lapseCount()
        );
    }

    private BigDecimal score(PracticeFeedback feedback) {
        return switch (feedback) {
            case AGAIN -> BigDecimal.ZERO;
            case HARD -> BigDecimal.valueOf(70);
            case GOOD -> BigDecimal.valueOf(100);
        };
    }
}
