package com.sherwinzeng.mementomed.education.application.session;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import com.sherwinzeng.mementomed.education.application.common.EducationConflictException;
import com.sherwinzeng.mementomed.education.application.session.runtime.StudySessionRuntime;
import com.sherwinzeng.mementomed.education.application.session.runtime.StudySessionRuntimeCacheMissException;
import com.sherwinzeng.mementomed.education.domain.session.StudySession;
import com.sherwinzeng.mementomed.education.domain.session.StudySessionItem;

/**
 * Deterministic in-memory runtime used by application-service unit tests.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
final class InMemoryStudySessionRuntime implements StudySessionRuntime {
    private final Map<String, RuntimeState> sessions = new ConcurrentHashMap<>();

    @Override
    public void initialize(StudySession session) {
        sessions.computeIfAbsent(session.sessionId(), ignored -> new RuntimeState(session));
    }

    @Override
    public CardDelivery issueCards(Long learnerId, String sessionId, int afterPosition, int limit) {
        RuntimeState state = require(sessionId, learnerId);
        List<ItemState> items = state.items.values().stream()
                .filter(item -> item.position() > afterPosition)
                .limit(limit)
                .toList();
        Integer nextPosition = items.isEmpty() ? null : items.get(items.size() - 1).position();
        boolean hasMore = state.items.values().stream()
                .anyMatch(item -> nextPosition != null && item.position() > nextPosition);
        return new CardDelivery(
                sessionId,
                limit,
                afterPosition,
                nextPosition,
                hasMore,
                state.sessionVersion,
                state.persistedVersion,
                items
        );
    }

    @Override
    public SessionSnapshot load(Long learnerId, String sessionId, List<String> itemIds) {
        RuntimeState state = require(sessionId, learnerId);
        Map<String, ItemState> selected = new LinkedHashMap<>();
        itemIds.forEach(itemId -> {
            ItemState item = state.items.get(itemId);
            if (item != null) {
                selected.put(itemId, item);
            }
        });
        return new SessionSnapshot(
                sessionId,
                learnerId,
                state.sessionVersion,
                state.persistedVersion,
                state.answerOrdinal,
                state.items.size(),
                state.completedCount,
                state.completedCount == state.items.size() ? "COMPLETING" : "ACTIVE",
                Map.copyOf(selected)
        );
    }

    @Override
    public Optional<BatchReceipt> findBatch(Long learnerId, String sessionId, String batchId) {
        return Optional.ofNullable(require(sessionId, learnerId).receipts.get(batchId));
    }

    @Override
    public synchronized BatchReceipt accept(FeedbackAcceptance acceptance) {
        RuntimeState state = require(acceptance.sessionId(), acceptance.learnerId());
        BatchReceipt existing = state.receipts.get(acceptance.batchId());
        if (existing != null) {
            if (!state.requestHashes.get(acceptance.batchId()).equals(acceptance.requestHash())) {
                throw new EducationConflictException("batchId has already been used for different feedback content");
            }
            return existing;
        }
        int acceptedCount = 0;
        int duplicateCount = 0;
        for (Transition transition : acceptance.transitions()) {
            if (!transition.accepted()) {
                duplicateCount++;
                continue;
            }
            ItemState current = state.items.get(transition.itemId());
            state.items.put(transition.itemId(), new ItemState(
                    current.itemId(),
                    current.position(),
                    current.termId(),
                    current.department(),
                    current.source(),
                    transition.status(),
                    transition.presentationCount(),
                    transition.learningStep(),
                    transition.attemptId(),
                    transition.schedulingFeedback(),
                    transition.responseDurationMillis(),
                    transition.hintUsed(),
                    transition.answeredAt(),
                    transition.completedAt()
            ));
            acceptedCount++;
            state.answerOrdinal++;
            if (transition.graduated()) {
                state.completedCount++;
            }
        }
        if (acceptedCount > 0) {
            state.sessionVersion++;
        }
        BatchReceipt receipt = new BatchReceipt(
                acceptance.batchId(),
                acceptance.sessionId(),
                "SERVER_ACCEPTED",
                acceptance.attempts().size(),
                acceptedCount,
                duplicateCount,
                0,
                null,
                acceptance.receivedAt(),
                null,
                state.sessionVersion,
                state.persistedVersion
        );
        state.requestHashes.put(acceptance.batchId(), acceptance.requestHash());
        state.receipts.put(acceptance.batchId(), receipt);
        return receipt;
    }

    @Override
    public void markPersisted(String sessionId, String batchId, long acceptedVersion, Instant persistedAt) {
        RuntimeState state = sessions.get(sessionId);
        if (state != null) {
            state.persistedVersion = Math.max(state.persistedVersion, acceptedVersion);
        }
    }

    @Override
    public void markFailed(String sessionId, String batchId, String reason, boolean permanent) {
    }

    private RuntimeState require(String sessionId, Long learnerId) {
        RuntimeState state = sessions.get(sessionId);
        if (state == null || !state.learnerId.equals(learnerId)) {
            throw new StudySessionRuntimeCacheMissException(sessionId);
        }
        return state;
    }

    private static final class RuntimeState {
        private final Long learnerId;
        private final Map<String, ItemState> items = new LinkedHashMap<>();
        private final Map<String, BatchReceipt> receipts = new ConcurrentHashMap<>();
        private final Map<String, String> requestHashes = new ConcurrentHashMap<>();
        private long sessionVersion;
        private long persistedVersion;
        private int answerOrdinal;
        private int completedCount;

        private RuntimeState(StudySession session) {
            learnerId = session.learnerId();
            sessionVersion = session.sessionVersion();
            persistedVersion = session.sessionVersion();
            session.items().forEach(item -> {
                items.put(item.itemId(), ItemState.from(item));
                if (item.status() == StudySessionItem.Status.COMPLETED) {
                    completedCount++;
                }
            });
        }
    }
}
