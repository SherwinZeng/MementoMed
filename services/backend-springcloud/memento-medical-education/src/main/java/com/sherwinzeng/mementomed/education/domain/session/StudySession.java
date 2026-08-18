package com.sherwinzeng.mementomed.education.domain.session;

import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Aggregate root for one deterministic learner study session on a local study date.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public final class StudySession {
    private final String sessionId;
    private final Long learnerId;
    private final LocalDate studyDate;
    private final long planVersion;
    private final int sessionSequence;
    private final int dailyNewWordTarget;
    private final int dueReviewCount;
    private final int reviewItemCount;
    private final int newItemCount;
    private final List<StudySessionItem> items;
    private long sessionVersion;
    private Status status;
    private final Instant createdAt;
    private Instant updatedAt;
    private Instant completedAt;

    private StudySession(
            String sessionId,
            Long learnerId,
            LocalDate studyDate,
            long planVersion,
            int sessionSequence,
            int dailyNewWordTarget,
            int dueReviewCount,
            int reviewItemCount,
            int newItemCount,
            List<StudySessionItem> items,
            long sessionVersion,
            Status status,
            Instant createdAt,
            Instant updatedAt,
            Instant completedAt
    ) {
        this.sessionId = requireNotBlank(sessionId, "sessionId");
        this.learnerId = requirePositive(learnerId, "learnerId");
        this.studyDate = Objects.requireNonNull(studyDate, "studyDate must not be null");
        if (planVersion <= 0 || sessionSequence <= 0) {
            throw new IllegalArgumentException("planVersion and sessionSequence must be positive");
        }
        if (dailyNewWordTarget < 0 || dueReviewCount < 0 || reviewItemCount < 0 || newItemCount < 0) {
            throw new IllegalArgumentException("Session counts must not be negative");
        }
        this.planVersion = planVersion;
        this.sessionSequence = sessionSequence;
        this.dailyNewWordTarget = dailyNewWordTarget;
        this.dueReviewCount = dueReviewCount;
        this.reviewItemCount = reviewItemCount;
        this.newItemCount = newItemCount;
        this.items = validateItems(items, reviewItemCount, newItemCount);
        if (sessionVersion <= 0) {
            throw new IllegalArgumentException("sessionVersion must be positive");
        }
        this.sessionVersion = sessionVersion;
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt must not be null");
        this.completedAt = completedAt;
    }

    public static StudySession create(
            String sessionId,
            Long learnerId,
            LocalDate studyDate,
            long planVersion,
            int sessionSequence,
            int dailyNewWordTarget,
            int dueReviewCount,
            List<StudySessionItem> items,
            Instant createdAt
    ) {
        int reviewCount = (int) items.stream().filter(item -> item.source() == StudySessionItem.Source.REVIEW).count();
        int newCount = items.size() - reviewCount;
        Status initialStatus = items.isEmpty() ? Status.COMPLETED : Status.ACTIVE;
        Instant completedAt = items.isEmpty() ? createdAt : null;
        return new StudySession(
                sessionId,
                learnerId,
                studyDate,
                planVersion,
                sessionSequence,
                dailyNewWordTarget,
                dueReviewCount,
                reviewCount,
                newCount,
                items,
                1,
                initialStatus,
                createdAt,
                createdAt,
                completedAt
        );
    }

    public static StudySession rehydrate(
            String sessionId,
            Long learnerId,
            LocalDate studyDate,
            long planVersion,
            int sessionSequence,
            int dailyNewWordTarget,
            int dueReviewCount,
            int reviewItemCount,
            int newItemCount,
            List<StudySessionItem> items,
            long sessionVersion,
            Status status,
            Instant createdAt,
            Instant updatedAt,
            Instant completedAt
    ) {
        return new StudySession(
                sessionId,
                learnerId,
                studyDate,
                planVersion,
                sessionSequence,
                dailyNewWordTarget,
                dueReviewCount,
                reviewItemCount,
                newItemCount,
                items,
                sessionVersion,
                status,
                createdAt,
                updatedAt,
                completedAt
        );
    }

    public StudySessionItem requireItem(String itemId) {
        return items.stream()
                .filter(candidate -> candidate.itemId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Item is not part of this study session"));
    }

    public void recordAcceptedBatch(int acceptedAttemptCount, Instant acceptedAt) {
        if (acceptedAttemptCount < 0) {
            throw new IllegalArgumentException("acceptedAttemptCount must not be negative");
        }
        if (acceptedAttemptCount == 0) {
            return;
        }
        sessionVersion++;
        updatedAt = Objects.requireNonNull(acceptedAt, "acceptedAt must not be null");
        if (items.stream().allMatch(candidate -> candidate.status() == StudySessionItem.Status.COMPLETED)) {
            status = Status.COMPLETED;
            completedAt = acceptedAt;
        }
    }

    private static List<StudySessionItem> validateItems(
            List<StudySessionItem> items,
            int expectedReviewCount,
            int expectedNewCount
    ) {
        List<StudySessionItem> sessionItems = List.copyOf(Objects.requireNonNull(items, "items must not be null"));
        Set<Long> termIds = new HashSet<>();
        Set<Integer> positions = new HashSet<>();
        int reviewCount = 0;
        for (StudySessionItem item : sessionItems) {
            Objects.requireNonNull(item, "session item must not be null");
            if (!termIds.add(item.termId())) {
                throw new IllegalArgumentException("Duplicate term in study session: " + item.termId());
            }
            if (!positions.add(item.position())) {
                throw new IllegalArgumentException("Duplicate position in study session: " + item.position());
            }
            if (item.source() == StudySessionItem.Source.REVIEW) {
                reviewCount++;
            }
        }
        if (reviewCount != expectedReviewCount || sessionItems.size() - reviewCount != expectedNewCount) {
            throw new IllegalArgumentException("Session item source counts do not match session totals");
        }
        return sessionItems;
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

    public String sessionId() { return sessionId; }
    public Long learnerId() { return learnerId; }
    public LocalDate studyDate() { return studyDate; }
    public long planVersion() { return planVersion; }
    public int sessionSequence() { return sessionSequence; }
    public int dailyNewWordTarget() { return dailyNewWordTarget; }
    public int dueReviewCount() { return dueReviewCount; }
    public int reviewItemCount() { return reviewItemCount; }
    public int newItemCount() { return newItemCount; }
    public List<StudySessionItem> items() { return items; }
    public long sessionVersion() { return sessionVersion; }
    public Status status() { return status; }
    public Instant createdAt() { return createdAt; }
    public Instant updatedAt() { return updatedAt; }
    public Instant completedAt() { return completedAt; }

    public enum Status {
        ACTIVE,
        COMPLETED
    }
}
