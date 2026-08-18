package com.sherwinzeng.mementomed.education.domain.plan;

import java.time.Instant;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import com.sherwinzeng.mementomed.education.domain.memory.MemoryAlgorithmCode;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalDepartment;

/**
 * Aggregate root for a learner's long-term medical vocabulary study plan.
 *
 * <p>The plan is created once and then versioned whenever settings or the memory algorithm change.
 * A version change invalidates deterministic daily-session seeds without rewriting past sessions.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public final class LearnerStudyPlan {
    public static final int MIN_DAILY_NEW_WORDS = 10;
    public static final int MAX_DAILY_NEW_WORDS = 200;
    public static final int DAILY_NEW_WORD_STEP = 5;
    public static final int DEFAULT_DAILY_NEW_WORDS = 50;

    private final Long learnerId;
    private MemoryAlgorithmCode memoryAlgorithm;
    private int dailyNewWordTarget;
    private ZoneId timeZone;
    private List<StudyPlanDepartment> departments;
    private long version;
    private final Instant createdAt;
    private Instant updatedAt;

    private LearnerStudyPlan(
            Long learnerId,
            MemoryAlgorithmCode memoryAlgorithm,
            int dailyNewWordTarget,
            ZoneId timeZone,
            List<StudyPlanDepartment> departments,
            long version,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.learnerId = requirePositive(learnerId, "learnerId");
        this.memoryAlgorithm = Objects.requireNonNull(memoryAlgorithm, "memoryAlgorithm must not be null");
        this.dailyNewWordTarget = requireDailyNewWordTarget(dailyNewWordTarget);
        this.timeZone = Objects.requireNonNull(timeZone, "timeZone must not be null");
        this.departments = validateDepartments(departments);
        if (version <= 0) {
            throw new IllegalArgumentException("version must be positive");
        }
        this.version = version;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt must not be null");
        if (updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException("updatedAt must not be before createdAt");
        }
    }

    public static LearnerStudyPlan create(
            Long learnerId,
            MemoryAlgorithmCode memoryAlgorithm,
            int dailyNewWordTarget,
            ZoneId timeZone,
            List<StudyPlanDepartment> departments,
            Instant createdAt
    ) {
        return new LearnerStudyPlan(
                learnerId,
                memoryAlgorithm,
                dailyNewWordTarget,
                timeZone,
                departments,
                1L,
                createdAt,
                createdAt
        );
    }

    public static LearnerStudyPlan rehydrate(
            Long learnerId,
            MemoryAlgorithmCode memoryAlgorithm,
            int dailyNewWordTarget,
            ZoneId timeZone,
            List<StudyPlanDepartment> departments,
            long version,
            Instant createdAt,
            Instant updatedAt
    ) {
        return new LearnerStudyPlan(
                learnerId,
                memoryAlgorithm,
                dailyNewWordTarget,
                timeZone,
                departments,
                version,
                createdAt,
                updatedAt
        );
    }

    public void updateSettings(
            int dailyNewWordTarget,
            ZoneId timeZone,
            List<StudyPlanDepartment> departments,
            Instant changedAt
    ) {
        this.dailyNewWordTarget = requireDailyNewWordTarget(dailyNewWordTarget);
        this.timeZone = Objects.requireNonNull(timeZone, "timeZone must not be null");
        this.departments = validateDepartments(departments);
        advanceVersion(changedAt);
    }

    public void changeMemoryAlgorithm(MemoryAlgorithmCode targetAlgorithm, Instant changedAt) {
        Objects.requireNonNull(targetAlgorithm, "targetAlgorithm must not be null");
        if (targetAlgorithm == memoryAlgorithm) {
            return;
        }
        this.memoryAlgorithm = targetAlgorithm;
        advanceVersion(changedAt);
    }

    private void advanceVersion(Instant changedAt) {
        Objects.requireNonNull(changedAt, "changedAt must not be null");
        if (changedAt.isBefore(updatedAt)) {
            throw new IllegalArgumentException("changedAt must not be before updatedAt");
        }
        version++;
        updatedAt = changedAt;
    }

    private static List<StudyPlanDepartment> validateDepartments(List<StudyPlanDepartment> departments) {
        List<StudyPlanDepartment> selections = List.copyOf(
                Objects.requireNonNull(departments, "departments must not be null")
        );
        if (selections.isEmpty()) {
            throw new IllegalArgumentException("At least one medical department is required");
        }
        Set<MedicalDepartment> uniqueDepartments = new HashSet<>();
        int primaryCount = 0;
        for (StudyPlanDepartment selection : selections) {
            Objects.requireNonNull(selection, "department selection must not be null");
            if (!uniqueDepartments.add(selection.department())) {
                throw new IllegalArgumentException(
                        "Duplicate medical department: " + selection.department().code()
                );
            }
            if (selection.primaryDepartment()) {
                primaryCount++;
            }
        }
        if (primaryCount > 1) {
            throw new IllegalArgumentException("Only one primary medical department is allowed");
        }
        return selections;
    }

    private static int requireDailyNewWordTarget(int value) {
        if (value < MIN_DAILY_NEW_WORDS || value > MAX_DAILY_NEW_WORDS) {
            throw new IllegalArgumentException("dailyNewWordTarget must be between 10 and 200");
        }
        if (value % DAILY_NEW_WORD_STEP != 0) {
            throw new IllegalArgumentException("dailyNewWordTarget must use a step of 5");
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

    public Long learnerId() {
        return learnerId;
    }

    public MemoryAlgorithmCode memoryAlgorithm() {
        return memoryAlgorithm;
    }

    public int dailyNewWordTarget() {
        return dailyNewWordTarget;
    }

    public ZoneId timeZone() {
        return timeZone;
    }

    public List<StudyPlanDepartment> departments() {
        return departments;
    }

    public long version() {
        return version;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }
}
