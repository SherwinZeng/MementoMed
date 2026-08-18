package com.sherwinzeng.mementomed.education.domain.study;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

import lombok.Getter;
import lombok.experimental.Accessors;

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
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Accessors(fluent = true)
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
     * Repository code must use {@link #rehydrate(Long, Long, StudyItemType, String, Status, Instant,
     * Instant, int, int, BigDecimal, BigDecimal, String)} when rebuilding persisted progress.</p>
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
     * Rebuilds a learner progress aggregate from persistence.
     *
     * <p>This factory is intentionally explicit so infrastructure mappings cannot bypass aggregate
     * invariants. It should only be used by repository implementations that are translating stored
     * medical learning progress back into the domain model.</p>
     *
     * @param learnerId learner identifier
     * @param studyItemId unified study item identifier
     * @param studyItemType content type, such as vocabulary card or drug calculation question
     * @param memoryAlgorithmCode selected memory scheduling algorithm code
     * @param status persisted learning status
     * @param nextReviewAt next time when the item should be reviewed
     * @param lastPracticedAt latest completed practice time
     * @param practiceCount number of completed practice attempts
     * @param lapseCount number of failed recall attempts
     * @param masteryLevel normalized mastery ratio in [0, 1]
     * @param memoryStrength normalized memory strength ratio in [0, 1]
     * @param algorithmStateJson algorithm-specific state snapshot
     * @return rehydrated learner progress aggregate
     */
    public static LearnerStudyProgress rehydrate(
            Long learnerId,
            Long studyItemId,
            StudyItemType studyItemType,
            String memoryAlgorithmCode,
            Status status,
            Instant nextReviewAt,
            Instant lastPracticedAt,
            int practiceCount,
            int lapseCount,
            BigDecimal masteryLevel,
            BigDecimal memoryStrength,
            String algorithmStateJson
    ) {
        LearnerStudyProgress progress = new LearnerStudyProgress(
                learnerId,
                studyItemId,
                studyItemType,
                memoryAlgorithmCode,
                nextReviewAt
        );
        progress.status = Objects.requireNonNull(status, "status must not be null");
        progress.lastPracticedAt = lastPracticedAt;
        progress.practiceCount = requireNonNegative(practiceCount, "practiceCount");
        progress.lapseCount = requireValidLapseCount(lapseCount, progress.practiceCount);
        progress.masteryLevel = requireRatio(masteryLevel, "masteryLevel");
        progress.memoryStrength = requireRatio(memoryStrength, "memoryStrength");
        progress.algorithmStateJson = normalizeAlgorithmStateJson(algorithmStateJson);
        return progress;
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

    private static int requireNonNegative(int value, String fieldName) {
        if (value < 0) {
            throw new IllegalArgumentException(fieldName + " must not be negative");
        }
        return value;
    }

    private static int requireValidLapseCount(int lapseCount, int practiceCount) {
        requireNonNegative(lapseCount, "lapseCount");
        if (lapseCount > practiceCount) {
            throw new IllegalArgumentException("lapseCount must not be greater than practiceCount");
        }
        return lapseCount;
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
        NEW(true, "study.progress.status.new"),

        /**
         * The learner is still building initial memory for the item.
         */
        LEARNING(true, "study.progress.status.learning"),

        /**
         * The item has entered scheduled review.
         */
        REVIEWING(true, "study.progress.status.reviewing"),

        /**
         * The item has reached the configured mastery threshold and remains reviewable.
         */
        MASTERED(true, "study.progress.status.mastered"),

        /**
         * The learner or system has paused the item from review.
         */
        SUSPENDED(false, "study.progress.status.suspended");

        private final boolean reviewable;
        private final String messageKey;

        Status(boolean reviewable, String messageKey) {
            this.reviewable = reviewable;
            this.messageKey = messageKey;
        }

        /**
         * Indicates whether the status can appear in due-review queries.
         *
         * @return true when the item can still be scheduled
         */
        public boolean reviewable() {
            return reviewable;
        }

        /**
         * Returns the i18n message key used by interface assemblers or DTO converters.
         *
         * @return message key that can be resolved by the backend message source
         */
        public String messageKey() {
            return messageKey;
        }
    }
}
