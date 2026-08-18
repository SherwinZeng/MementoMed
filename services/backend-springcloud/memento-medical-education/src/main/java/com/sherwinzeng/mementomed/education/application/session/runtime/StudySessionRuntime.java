package com.sherwinzeng.mementomed.education.application.session.runtime;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.sherwinzeng.mementomed.education.application.session.FeedbackAttemptCommand;
import com.sherwinzeng.mementomed.education.domain.session.StudySession;
import com.sherwinzeng.mementomed.education.domain.session.StudySessionItem;
import com.sherwinzeng.mementomed.education.domain.study.PracticeFeedback;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalDepartment;

/**
 * Active runtime port for one complete daily study session.
 *
 * <p>MySQL owns the rebuildable session inventory. Implementations of this port own only the
 * high-frequency delivery, in-session learning state, idempotency receipts, and persistence
 * watermarks used while the learner is actively studying.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface StudySessionRuntime {
    void initialize(StudySession session);

    CardDelivery issueCards(Long learnerId, String sessionId, int afterPosition, int limit);

    SessionSnapshot load(Long learnerId, String sessionId, List<String> itemIds);

    Optional<BatchReceipt> findBatch(Long learnerId, String sessionId, String batchId);

    BatchReceipt accept(FeedbackAcceptance acceptance);

    void markPersisted(String sessionId, String batchId, long acceptedVersion, Instant persistedAt);

    void markFailed(String sessionId, String batchId, String reason, boolean permanent);

    record ItemState(
            String itemId,
            int position,
            @JsonSerialize(using = ToStringSerializer.class)
            Long termId,
            @JsonSerialize(using = ToStringSerializer.class)
            Long contextId,
            MedicalDepartment department,
            StudySessionItem.Source source,
            StudySessionItem.Status status,
            int presentationCount,
            int learningStep,
            String attemptId,
            PracticeFeedback feedback,
            Long responseDurationMillis,
            Boolean hintUsed,
            Instant lastAnsweredAt,
            Instant completedAt
    ) {
        public ItemState(
                String itemId,
                int position,
                Long termId,
                MedicalDepartment department,
                StudySessionItem.Source source,
                StudySessionItem.Status status,
                int presentationCount,
                int learningStep,
                String attemptId,
                PracticeFeedback feedback,
                Long responseDurationMillis,
                Boolean hintUsed,
                Instant lastAnsweredAt,
                Instant completedAt
        ) {
            this(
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

        public static ItemState from(StudySessionItem item) {
            return new ItemState(
                    item.itemId(),
                    item.position(),
                    item.termId(),
                    item.contextId(),
                    item.department(),
                    item.source(),
                    item.status(),
                    item.presentationCount(),
                    item.learningStep(),
                    item.attemptId(),
                    item.feedback(),
                    item.responseDurationMillis(),
                    item.hintUsed(),
                    item.lastAnsweredAt(),
                    item.completedAt()
            );
        }

        public StudySessionItem toDomain() {
            return StudySessionItem.rehydrate(
                    itemId,
                    position,
                    termId,
                    contextId == null ? termId : contextId,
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
    }

    record SessionSnapshot(
            String sessionId,
            Long learnerId,
            long sessionVersion,
            long persistedVersion,
            int answerOrdinal,
            int totalItemCount,
            int completedItemCount,
            String status,
            Map<String, ItemState> items
    ) {
    }

    record CardDelivery(
            String sessionId,
            int pageSize,
            int afterPosition,
            Integer nextPosition,
            boolean hasMore,
            long sessionVersion,
            long persistedVersion,
            List<ItemState> items
    ) {
    }

    record Transition(
            String attemptId,
            String itemId,
            int expectedPresentationCount,
            int presentationCount,
            int learningStep,
            int requiredLearningSteps,
            int reinsertAfterCards,
            StudySessionItem.Status status,
            PracticeFeedback acceptedFeedback,
            PracticeFeedback schedulingFeedback,
            long responseDurationMillis,
            boolean hintUsed,
            Instant answeredAt,
            Instant completedAt,
            boolean accepted,
            boolean graduated
    ) {
    }

    record FeedbackAcceptance(
            String batchId,
            Long learnerId,
            String sessionId,
            String requestHash,
            long baseRuntimeVersion,
            long clientExpectedVersion,
            Instant receivedAt,
            List<FeedbackAttemptCommand> attempts,
            List<Transition> transitions
    ) {
    }

    record BatchReceipt(
            String batchId,
            String sessionId,
            String status,
            int attemptCount,
            int acceptedCount,
            int duplicateCount,
            int retryCount,
            String failureReason,
            Instant receivedAt,
            Instant processedAt,
            long acceptedVersion,
            long persistedVersion
    ) {
        public boolean persisted() {
            return "PERSISTED".equals(status);
        }
    }
}
