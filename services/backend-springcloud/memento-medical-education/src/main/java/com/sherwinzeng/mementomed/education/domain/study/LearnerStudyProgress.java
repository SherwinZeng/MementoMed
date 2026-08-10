package com.sherwinzeng.mementomed.education.domain.study;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * Aggregate root representing a learner's long-term progress on one medical study item.
 *
 * <p>The aggregate is shared by medical vocabulary, clinical case practice, medication dosage
 * calculation, and formula memorization. It owns the generic learning state: review eligibility,
 * mastery level, memory strength, lapse count, and algorithm-specific state. The concrete medical
 * content stays outside this aggregate and is referenced by {@code studyItemId} plus
 * {@link StudyItemType}.</p>
 *
 * <p>Invariant: {@code masteryLevel} and {@code memoryStrength} are normalized ratios in [0, 1].
 * Scheduling algorithms may keep their private state in {@code algorithmStateJson}, but they must
 * still return normalized values for the common progress fields.</p>
 */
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

    /**
     * Creates a new progress aggregate for a learner and a study item.
     *
     * <p>The constructor is private to keep all new progress instances in a consistent NEW state.
     * Repository rehydration will be added separately when persistence is introduced.</p>
     */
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

    /**
     * Starts tracking a learner's progress for a medical study item.
     *
     * @param learnerId learner identifier
     * @param studyItemId unified study item identifier
     * @param studyItemType content type, such as vocabulary card or drug calculation question
     * @param memoryAlgorithmCode selected memory scheduling algorithm code
     * @param firstReviewAt first time when the item becomes available for study
     * @return new progress aggregate in NEW status
     */
    public static LearnerStudyProgress createNew(
            Long learnerId,
            Long studyItemId,
            StudyItemType studyItemType,
            String memoryAlgorithmCode,
            Instant firstReviewAt
    ) {
        return new LearnerStudyProgress(learnerId, studyItemId, studyItemType, memoryAlgorithmCode, firstReviewAt);
    }

    /**
     * Applies one practice result and the schedule calculated by the selected memory algorithm.
     *
     * <p>This method only enforces common progress invariants. It does not calculate the next
     * review time by itself, because Ebbinghaus, SM-2, FSRS, and exam-cramming policies may use
     * different formulas and private state.</p>
     *
     * @param performance learner's latest practice performance
     * @param nextReviewAt next review time returned by the memory policy
     * @param masteryLevel normalized mastery ratio in [0, 1]
     * @param memoryStrength normalized memory strength ratio in [0, 1]
     * @param algorithmStateJson algorithm-specific state snapshot
     */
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

    /**
     * Checks whether the item should be presented for study or review at the given time.
     *
     * @param now current scheduling time
     * @return true when the progress is reviewable and its next review time has arrived
     */
    public boolean dueAt(Instant now) {
        Objects.requireNonNull(now, "now must not be null");
        return status.reviewable() && !nextReviewAt.isAfter(now);
    }

    /**
     * Suspends the item from future review without deleting historical learning progress.
     */
    public void suspend() {
        this.status = Status.SUSPENDED;
    }

    /**
     * Resumes a suspended item and schedules its next review.
     *
     * @param nextReviewAt next time when the item should be shown again
     */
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

    /**
     * Resolves the common learning status from normalized mastery and the latest recall result.
     */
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

    /**
     * Common progress status for any medical study item.
     */
    public enum Status {
        /**
         * The learner has not practiced this item yet.
         */
        NEW(true),

        /**
         * The learner is still building initial memory for the item.
         */
        LEARNING(true),

        /**
         * The item has entered scheduled review.
         */
        REVIEWING(true),

        /**
         * The item has reached the configured mastery threshold and remains reviewable.
         */
        MASTERED(true),

        /**
         * The learner or system has paused the item from review.
         */
        SUSPENDED(false);

        private final boolean reviewable;

        Status(boolean reviewable) {
            this.reviewable = reviewable;
        }

        /**
         * Indicates whether the status can appear in due-review queries.
         *
         * @return true when the item can still be scheduled
         */
        public boolean reviewable() {
            return reviewable;
        }
    }
}
