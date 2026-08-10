package com.sherwinzeng.mementomed.education.domain.study;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

public class LearnerStudyProgress {
    private static final BigDecimal MIN_RATIO = BigDecimal.ZERO;
    private static final BigDecimal MAX_RATIO = BigDecimal.ONE;
    private static final BigDecimal MASTERED_THRESHOLD = BigDecimal.valueOf(0.85);

    private final Long learnerId;
    private final Long studyItemId;
    private final StudyItemType studyItemType;
    private final String memoryAlgorithmCode;
    private Status status;
    private Instant nextReviewAt;
    private Instant lastPracticedAt;
    private int practiceCount;
    private int lapseCount;
    private BigDecimal masteryLevel;
    private BigDecimal memoryStrength;
    private String algorithmStateJson;

    private LearnerStudyProgress(
            Long learnerId,
            Long studyItemId,
            StudyItemType studyItemType,
            String memoryAlgorithmCode,
            Instant nextReviewAt
    ) {
        this.learnerId = requirePositive(learnerId, "learnerId");
        this.studyItemId = requirePositive(studyItemId, "studyItemId");
        this.studyItemType = Objects.requireNonNull(studyItemType, "studyItemType must not be null");
        this.memoryAlgorithmCode = requireNotBlank(memoryAlgorithmCode, "memoryAlgorithmCode");
        this.status = Status.NEW;
        this.nextReviewAt = Objects.requireNonNull(nextReviewAt, "nextReviewAt must not be null");
        this.masteryLevel = MIN_RATIO;
        this.memoryStrength = MIN_RATIO;
        this.algorithmStateJson = "{}";
    }

    public static LearnerStudyProgress createNew(
            Long learnerId,
            Long studyItemId,
            StudyItemType studyItemType,
            String memoryAlgorithmCode,
            Instant firstReviewAt
    ) {
        return new LearnerStudyProgress(learnerId, studyItemId, studyItemType, memoryAlgorithmCode, firstReviewAt);
    }

    public void applyPracticeResult(
            PracticePerformance performance,
            Instant nextReviewAt,
            BigDecimal masteryLevel,
            BigDecimal memoryStrength,
            String algorithmStateJson
    ) {
        Objects.requireNonNull(performance, "performance must not be null");
        this.lastPracticedAt = performance.practicedAt();
        this.nextReviewAt = Objects.requireNonNull(nextReviewAt, "nextReviewAt must not be null");
        this.masteryLevel = requireRatio(masteryLevel, "masteryLevel");
        this.memoryStrength = requireRatio(memoryStrength, "memoryStrength");
        this.algorithmStateJson = normalizeAlgorithmStateJson(algorithmStateJson);
        this.practiceCount++;
        if (performance.recallFailed()) {
            this.lapseCount++;
        }
        if (this.status != Status.SUSPENDED) {
            this.status = resolveStatus(performance);
        }
    }

    public boolean dueAt(Instant now) {
        Objects.requireNonNull(now, "now must not be null");
        return status.reviewable() && !nextReviewAt.isAfter(now);
    }

    public void suspend() {
        this.status = Status.SUSPENDED;
    }

    public void resume(Instant nextReviewAt) {
        this.nextReviewAt = Objects.requireNonNull(nextReviewAt, "nextReviewAt must not be null");
        this.status = practiceCount == 0 ? Status.NEW : Status.REVIEWING;
    }

    public Long learnerId() {
        return learnerId;
    }

    public Long studyItemId() {
        return studyItemId;
    }

    public StudyItemType studyItemType() {
        return studyItemType;
    }

    public String memoryAlgorithmCode() {
        return memoryAlgorithmCode;
    }

    public Status status() {
        return status;
    }

    public Instant nextReviewAt() {
        return nextReviewAt;
    }

    public Instant lastPracticedAt() {
        return lastPracticedAt;
    }

    public int practiceCount() {
        return practiceCount;
    }

    public int lapseCount() {
        return lapseCount;
    }

    public BigDecimal masteryLevel() {
        return masteryLevel;
    }

    public BigDecimal memoryStrength() {
        return memoryStrength;
    }

    public String algorithmStateJson() {
        return algorithmStateJson;
    }

    private Status resolveStatus(PracticePerformance performance) {
        if (masteryLevel.compareTo(MASTERED_THRESHOLD) >= 0 && !performance.recallFailed()) {
            return Status.MASTERED;
        }
        return practiceCount <= 1 ? Status.LEARNING : Status.REVIEWING;
    }

    private static Long requirePositive(Long value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        if (value <= 0) {
            throw new IllegalArgumentException(fieldName + " must be positive");
        }
        return value;
    }

    private static String requireNotBlank(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value;
    }

    private static BigDecimal requireRatio(BigDecimal value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        if (value.compareTo(MIN_RATIO) < 0 || value.compareTo(MAX_RATIO) > 0) {
            throw new IllegalArgumentException(fieldName + " must be between 0 and 1");
        }
        return value.stripTrailingZeros();
    }

    private static String normalizeAlgorithmStateJson(String algorithmStateJson) {
        if (algorithmStateJson == null || algorithmStateJson.isBlank()) {
            return "{}";
        }
        return algorithmStateJson;
    }

    public enum Status {
        NEW(true),
        LEARNING(true),
        REVIEWING(true),
        MASTERED(true),
        SUSPENDED(false);

        private final boolean reviewable;

        Status(boolean reviewable) {
            this.reviewable = reviewable;
        }

        public boolean reviewable() {
            return reviewable;
        }
    }
}
