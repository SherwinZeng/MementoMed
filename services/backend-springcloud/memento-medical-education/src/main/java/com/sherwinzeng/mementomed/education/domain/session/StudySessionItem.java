package com.sherwinzeng.mementomed.education.domain.session;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

import com.sherwinzeng.mementomed.education.domain.study.PracticeFeedback;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalDepartment;

/**
 * One stable vocabulary slot inside a daily study session.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public final class StudySessionItem {
    private final String itemId;
    private final int position;
    private final Long termId;
    private final Long contextId;
    private final MedicalDepartment department;
    private final Source source;
    private Status status;
    private int presentationCount;
    private int learningStep;
    private String attemptId;
    private PracticeFeedback feedback;
    private Long responseDurationMillis;
    private Boolean hintUsed;
    private Instant lastAnsweredAt;
    private Instant completedAt;

    private StudySessionItem(
            String itemId,
            int position,
            Long termId,
            Long contextId,
            MedicalDepartment department,
            Source source,
            Status status,
            int presentationCount,
            int learningStep,
            String attemptId,
            PracticeFeedback feedback,
            Long responseDurationMillis,
            Boolean hintUsed,
            Instant lastAnsweredAt,
            Instant completedAt
    ) {
        this.itemId = requireNotBlank(itemId, "itemId");
        if (position < 0) {
            throw new IllegalArgumentException("position must not be negative");
        }
        this.position = position;
        this.termId = requirePositive(termId, "termId");
        this.contextId = requirePositive(contextId, "contextId");
        this.department = Objects.requireNonNull(department, "department must not be null");
        this.source = Objects.requireNonNull(source, "source must not be null");
        this.status = Objects.requireNonNull(status, "status must not be null");
        if (presentationCount < 0 || learningStep < 0) {
            throw new IllegalArgumentException("Learning counters must not be negative");
        }
        this.presentationCount = presentationCount;
        this.learningStep = learningStep;
        this.attemptId = attemptId;
        this.feedback = feedback;
        this.responseDurationMillis = responseDurationMillis;
        this.hintUsed = hintUsed;
        this.lastAnsweredAt = lastAnsweredAt;
        this.completedAt = completedAt;
        validateLearningState();
    }

    public static StudySessionItem pending(
            String sessionId,
            int position,
            Long termId,
            Long contextId,
            MedicalDepartment department,
            Source source
    ) {
        return new StudySessionItem(
                sessionId + ":" + position,
                position,
                termId,
                contextId,
                department,
                source,
                Status.PENDING,
                0,
                0,
                null,
                null,
                null,
                null,
                null,
                null
        );
    }

    public static StudySessionItem pending(
            String sessionId,
            int position,
            Long termId,
            MedicalDepartment department,
            Source source
    ) {
        return pending(sessionId, position, termId, termId, department, source);
    }

    public static StudySessionItem rehydrate(
            String itemId,
            int position,
            Long termId,
            Long contextId,
            MedicalDepartment department,
            Source source,
            Status status,
            int presentationCount,
            int learningStep,
            String attemptId,
            PracticeFeedback feedback,
            Long responseDurationMillis,
            Boolean hintUsed,
            Instant lastAnsweredAt,
            Instant completedAt
    ) {
        return new StudySessionItem(
                itemId,
                position,
                termId,
                contextId,
                department,
                source,
                status,
                presentationCount,
                learningStep,
                attemptId,
                feedback,
                responseDurationMillis,
                hintUsed,
                lastAnsweredAt,
                completedAt
        );
    }

    public static StudySessionItem rehydrate(
            String itemId,
            int position,
            Long termId,
            MedicalDepartment department,
            Source source,
            Status status,
            int presentationCount,
            int learningStep,
            String attemptId,
            PracticeFeedback feedback,
            Long responseDurationMillis,
            Boolean hintUsed,
            Instant lastAnsweredAt,
            Instant completedAt
    ) {
        return rehydrate(
                itemId,
                position,
                termId,
                termId,
                department,
                source,
                status,
                presentationCount,
                learningStep,
                attemptId,
                feedback,
                responseDurationMillis,
                hintUsed,
                lastAnsweredAt,
                completedAt
        );
    }

    public PresentationResult recordPresentation(
            String attemptId,
            int presentationNumber,
            PracticeFeedback feedback,
            Duration responseDuration,
            boolean hintUsed,
            Instant answeredAt,
            int activePoolSize,
            InSessionLearningPolicy learningPolicy
    ) {
        String normalizedAttemptId = requireNotBlank(attemptId, "attemptId");
        if (presentationNumber <= presentationCount) {
            PresentationOutcome outcome = presentationNumber == presentationCount
                    && Objects.equals(this.attemptId, normalizedAttemptId)
                    ? PresentationOutcome.DUPLICATE
                    : PresentationOutcome.SUPERSEDED;
            return terminalResult(outcome);
        }
        if (status == Status.COMPLETED) {
            return terminalResult(PresentationOutcome.SUPERSEDED);
        }
        if (presentationNumber != presentationCount + 1) {
            throw new IllegalStateException(
                    "Study feedback arrived out of order: expected presentation "
                            + (presentationCount + 1) + " but received " + presentationNumber
            );
        }
        Objects.requireNonNull(responseDuration, "responseDuration must not be null");
        if (responseDuration.isNegative() || responseDuration.compareTo(Duration.ofHours(1)) > 0) {
            throw new IllegalArgumentException("responseDuration must be between zero and one hour");
        }
        PracticeFeedback acceptedFeedback = Objects.requireNonNull(feedback, "feedback must not be null");
        InSessionLearningPolicy.Decision decision = Objects.requireNonNull(
                learningPolicy,
                "learningPolicy must not be null"
        ).decide(
                source,
                status,
                learningStep,
                presentationNumber,
                activePoolSize,
                itemId,
                acceptedFeedback
        );

        this.presentationCount = presentationNumber;
        this.learningStep = decision.learningStep();
        this.attemptId = normalizedAttemptId;
        this.feedback = conservativeFeedback(this.feedback, acceptedFeedback);
        this.responseDurationMillis = responseDuration.toMillis();
        this.hintUsed = hintUsed;
        this.lastAnsweredAt = Objects.requireNonNull(answeredAt, "answeredAt must not be null");
        this.completedAt = decision.graduated() ? answeredAt : null;
        this.status = decision.graduated() ? Status.COMPLETED : Status.LEARNING;
        return new PresentationResult(
                PresentationOutcome.ACCEPTED,
                decision.graduated(),
                decision.learningStep(),
                decision.requiredLearningSteps(),
                decision.reinsertAfterCards(),
                this.feedback
        );
    }

    private PracticeFeedback conservativeFeedback(PracticeFeedback current, PracticeFeedback accepted) {
        if (current == null || current == PracticeFeedback.GOOD) {
            return accepted;
        }
        if (current == PracticeFeedback.AGAIN || accepted == PracticeFeedback.AGAIN) {
            return PracticeFeedback.AGAIN;
        }
        return PracticeFeedback.HARD;
    }

    private PresentationResult terminalResult(PresentationOutcome outcome) {
        int requiredSteps = source == Source.NEW
                ? InSessionLearningPolicy.NEW_CARD_REQUIRED_STEPS
                : presentationCount == 1 && learningStep == 0 && status == Status.COMPLETED
                        ? 1
                        : InSessionLearningPolicy.REVIEW_RELEARNING_REQUIRED_STEPS;
        return new PresentationResult(
                outcome,
                status == Status.COMPLETED,
                learningStep,
                requiredSteps,
                0,
                feedback
        );
    }

    private void validateLearningState() {
        boolean answerMetadataPresent = attemptId != null
                || feedback != null
                || responseDurationMillis != null
                || hintUsed != null
                || lastAnsweredAt != null
                || completedAt != null;
        if (status == Status.PENDING && (answerMetadataPresent || presentationCount != 0 || learningStep != 0)) {
            throw new IllegalArgumentException("Pending session item must not contain learning metadata");
        }
        if (status == Status.LEARNING || status == Status.COMPLETED) {
            if (presentationCount <= 0) {
                throw new IllegalArgumentException("Answered session item must have a positive presentation count");
            }
            requireNotBlank(attemptId, "attemptId");
            Objects.requireNonNull(feedback, "feedback is required for an answered session item");
            Objects.requireNonNull(responseDurationMillis, "responseDurationMillis is required for an answered item");
            Objects.requireNonNull(hintUsed, "hintUsed is required for an answered session item");
            Objects.requireNonNull(lastAnsweredAt, "lastAnsweredAt is required for an answered session item");
            if (responseDurationMillis < 0 || responseDurationMillis > Duration.ofHours(1).toMillis()) {
                throw new IllegalArgumentException("responseDurationMillis must be between zero and one hour");
            }
        }
        if (status == Status.LEARNING && completedAt != null) {
            throw new IllegalArgumentException("Learning session item must not have completedAt");
        }
        if (status == Status.COMPLETED && completedAt == null) {
            throw new IllegalArgumentException("Completed session item requires completedAt");
        }
    }

    private static String requireNotBlank(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value;
    }

    private static Long requirePositive(Long value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        if (value <= 0) {
            throw new IllegalArgumentException(fieldName + " must be positive");
        }
        return value;
    }

    public String itemId() {
        return itemId;
    }

    public int position() {
        return position;
    }

    public Long termId() {
        return termId;
    }

    public Long contextId() {
        return contextId;
    }

    public MedicalDepartment department() {
        return department;
    }

    public Source source() {
        return source;
    }

    public Status status() {
        return status;
    }

    public int presentationCount() {
        return presentationCount;
    }

    public int learningStep() {
        return learningStep;
    }

    public String attemptId() {
        return attemptId;
    }

    public PracticeFeedback feedback() {
        return feedback;
    }

    public Long responseDurationMillis() {
        return responseDurationMillis;
    }

    public Boolean hintUsed() {
        return hintUsed;
    }

    public Instant lastAnsweredAt() {
        return lastAnsweredAt;
    }

    public Instant completedAt() {
        return completedAt;
    }

    public enum Source {
        REVIEW,
        NEW
    }

    public enum Status {
        PENDING,
        LEARNING,
        COMPLETED
    }

    public enum PresentationOutcome {
        ACCEPTED,
        DUPLICATE,
        SUPERSEDED
    }

    public record PresentationResult(
            PresentationOutcome outcome,
            boolean graduated,
            int learningStep,
            int requiredLearningSteps,
            int reinsertAfterCards,
            PracticeFeedback schedulingFeedback
    ) {
    }
}
