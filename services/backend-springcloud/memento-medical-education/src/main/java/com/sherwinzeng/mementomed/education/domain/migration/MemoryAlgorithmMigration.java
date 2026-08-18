package com.sherwinzeng.mementomed.education.domain.migration;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

import com.sherwinzeng.mementomed.education.domain.memory.MemoryAlgorithmCode;

/**
 * State machine for one reversible learner memory-algorithm migration.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public final class MemoryAlgorithmMigration {
    public static final Duration ROLLBACK_WINDOW = Duration.ofDays(5);

    private final String migrationId;
    private final Long learnerId;
    private final MemoryAlgorithmCode sourceAlgorithm;
    private final MemoryAlgorithmCode targetAlgorithm;
    private Status status;
    private int totalItemCount;
    private int migratedItemCount;
    private int restoredItemCount;
    private final Instant requestedAt;
    private Instant startedAt;
    private Instant completedAt;
    private Instant rollbackDeadlineAt;
    private Instant rollbackStartedAt;
    private Instant rolledBackAt;
    private Instant failedAt;
    private String failureReason;

    private MemoryAlgorithmMigration(
            String migrationId,
            Long learnerId,
            MemoryAlgorithmCode sourceAlgorithm,
            MemoryAlgorithmCode targetAlgorithm,
            Status status,
            int totalItemCount,
            int migratedItemCount,
            int restoredItemCount,
            Instant requestedAt,
            Instant startedAt,
            Instant completedAt,
            Instant rollbackDeadlineAt,
            Instant rollbackStartedAt,
            Instant rolledBackAt,
            Instant failedAt,
            String failureReason
    ) {
        this.migrationId = requireNotBlank(migrationId, "migrationId");
        this.learnerId = requirePositive(learnerId, "learnerId");
        this.sourceAlgorithm = Objects.requireNonNull(sourceAlgorithm, "sourceAlgorithm must not be null");
        this.targetAlgorithm = Objects.requireNonNull(targetAlgorithm, "targetAlgorithm must not be null");
        if (sourceAlgorithm == targetAlgorithm) {
            throw new IllegalArgumentException("sourceAlgorithm and targetAlgorithm must be different");
        }
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.totalItemCount = requireNonNegative(totalItemCount, "totalItemCount");
        this.migratedItemCount = requireNonNegative(migratedItemCount, "migratedItemCount");
        this.restoredItemCount = requireNonNegative(restoredItemCount, "restoredItemCount");
        if (migratedItemCount > totalItemCount || restoredItemCount > migratedItemCount) {
            throw new IllegalArgumentException("Migration counters are inconsistent");
        }
        this.requestedAt = Objects.requireNonNull(requestedAt, "requestedAt must not be null");
        this.startedAt = startedAt;
        this.completedAt = completedAt;
        this.rollbackDeadlineAt = rollbackDeadlineAt;
        this.rollbackStartedAt = rollbackStartedAt;
        this.rolledBackAt = rolledBackAt;
        this.failedAt = failedAt;
        this.failureReason = normalizeOptional(failureReason);
    }

    public static MemoryAlgorithmMigration request(
            String migrationId,
            Long learnerId,
            MemoryAlgorithmCode sourceAlgorithm,
            MemoryAlgorithmCode targetAlgorithm,
            Instant requestedAt
    ) {
        return new MemoryAlgorithmMigration(
                migrationId,
                learnerId,
                sourceAlgorithm,
                targetAlgorithm,
                Status.REQUESTED,
                0,
                0,
                0,
                requestedAt,
                null,
                null,
                null,
                null,
                null,
                null,
                null
        );
    }

    public static MemoryAlgorithmMigration rehydrate(
            String migrationId,
            Long learnerId,
            MemoryAlgorithmCode sourceAlgorithm,
            MemoryAlgorithmCode targetAlgorithm,
            Status status,
            int totalItemCount,
            int migratedItemCount,
            int restoredItemCount,
            Instant requestedAt,
            Instant startedAt,
            Instant completedAt,
            Instant rollbackDeadlineAt,
            Instant rollbackStartedAt,
            Instant rolledBackAt,
            Instant failedAt,
            String failureReason
    ) {
        return new MemoryAlgorithmMigration(
                migrationId,
                learnerId,
                sourceAlgorithm,
                targetAlgorithm,
                status,
                totalItemCount,
                migratedItemCount,
                restoredItemCount,
                requestedAt,
                startedAt,
                completedAt,
                rollbackDeadlineAt,
                rollbackStartedAt,
                rolledBackAt,
                failedAt,
                failureReason
        );
    }

    public void start(int totalItemCount, Instant startedAt) {
        requireStatus(Status.REQUESTED);
        this.totalItemCount = requireNonNegative(totalItemCount, "totalItemCount");
        this.startedAt = requireNotBeforeRequest(startedAt, "startedAt");
        this.status = Status.RUNNING;
    }

    public void recordMigratedItem() {
        requireStatus(Status.RUNNING);
        if (migratedItemCount >= totalItemCount) {
            throw new IllegalStateException("All migration items have already been recorded");
        }
        migratedItemCount++;
    }

    public void complete(Instant completedAt) {
        requireStatus(Status.RUNNING);
        if (migratedItemCount != totalItemCount) {
            throw new IllegalStateException("Migration cannot complete before every item is converted");
        }
        this.completedAt = requireNotBefore(startedAt, completedAt, "completedAt");
        this.rollbackDeadlineAt = completedAt.plus(ROLLBACK_WINDOW);
        this.status = Status.COMPLETED;
    }

    public void fail(Instant failedAt, String failureReason) {
        if (status != Status.REQUESTED && status != Status.RUNNING) {
            throw invalidTransition(Status.FAILED);
        }
        this.failedAt = requireNotBeforeRequest(failedAt, "failedAt");
        this.failureReason = requireNotBlank(failureReason, "failureReason");
        this.status = Status.FAILED;
    }

    public void requestRollback(Instant requestedAt) {
        requireStatus(Status.COMPLETED);
        if (!rollbackAvailableAt(requestedAt)) {
            throw new IllegalStateException("The five-day rollback window has expired");
        }
        this.status = Status.ROLLBACK_REQUESTED;
    }

    public void beginRollback(Instant rollbackStartedAt) {
        requireStatus(Status.ROLLBACK_REQUESTED);
        if (rollbackDeadlineAt == null || rollbackStartedAt.isAfter(rollbackDeadlineAt)) {
            throw new IllegalStateException("The five-day rollback window has expired");
        }
        this.rollbackStartedAt = requireNotBefore(completedAt, rollbackStartedAt, "rollbackStartedAt");
        this.status = Status.ROLLING_BACK;
    }

    public void recordRestoredItem() {
        requireStatus(Status.ROLLING_BACK);
        if (restoredItemCount >= migratedItemCount) {
            throw new IllegalStateException("All migration snapshots have already been restored");
        }
        restoredItemCount++;
    }

    public void completeRollback(Instant rolledBackAt) {
        requireStatus(Status.ROLLING_BACK);
        if (restoredItemCount != migratedItemCount) {
            throw new IllegalStateException("Rollback cannot complete before every snapshot is restored");
        }
        this.rolledBackAt = requireNotBefore(rollbackStartedAt, rolledBackAt, "rolledBackAt");
        this.status = Status.ROLLED_BACK;
    }

    public void failRollback(Instant failedAt, String failureReason) {
        if (status != Status.ROLLBACK_REQUESTED && status != Status.ROLLING_BACK) {
            throw invalidTransition(Status.ROLLBACK_FAILED);
        }
        this.failedAt = requireNotBefore(rollbackStartedAt, failedAt, "failedAt");
        this.failureReason = requireNotBlank(failureReason, "failureReason");
        this.status = Status.ROLLBACK_FAILED;
    }

    public void expire(Instant expiredAt) {
        requireStatus(Status.COMPLETED);
        if (rollbackAvailableAt(expiredAt)) {
            throw new IllegalStateException("Migration cannot expire during its rollback window");
        }
        this.status = Status.EXPIRED;
    }

    public boolean rollbackAvailableAt(Instant instant) {
        Objects.requireNonNull(instant, "instant must not be null");
        return status == Status.COMPLETED
                && rollbackDeadlineAt != null
                && !instant.isAfter(rollbackDeadlineAt);
    }

    public boolean blocksAnotherMigration(Instant instant) {
        return switch (status) {
            case REQUESTED, RUNNING, ROLLBACK_REQUESTED, ROLLING_BACK -> true;
            case COMPLETED -> rollbackAvailableAt(instant);
            default -> false;
        };
    }

    private void requireStatus(Status expected) {
        if (status != expected) {
            throw invalidTransition(expected);
        }
    }

    private IllegalStateException invalidTransition(Status target) {
        return new IllegalStateException("Invalid migration transition from " + status + " to " + target);
    }

    private Instant requireNotBeforeRequest(Instant value, String fieldName) {
        return requireNotBefore(requestedAt, value, fieldName);
    }

    private static Instant requireNotBefore(Instant baseline, Instant value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        if (baseline != null && value.isBefore(baseline)) {
            throw new IllegalArgumentException(fieldName + " must not be before the previous transition");
        }
        return value;
    }

    private static int requireNonNegative(int value, String fieldName) {
        if (value < 0) {
            throw new IllegalArgumentException(fieldName + " must not be negative");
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

    private static String requireNotBlank(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value;
    }

    private static String normalizeOptional(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    public String migrationId() { return migrationId; }
    public Long learnerId() { return learnerId; }
    public MemoryAlgorithmCode sourceAlgorithm() { return sourceAlgorithm; }
    public MemoryAlgorithmCode targetAlgorithm() { return targetAlgorithm; }
    public Status status() { return status; }
    public int totalItemCount() { return totalItemCount; }
    public int migratedItemCount() { return migratedItemCount; }
    public int restoredItemCount() { return restoredItemCount; }
    public Instant requestedAt() { return requestedAt; }
    public Instant startedAt() { return startedAt; }
    public Instant completedAt() { return completedAt; }
    public Instant rollbackDeadlineAt() { return rollbackDeadlineAt; }
    public Instant rollbackStartedAt() { return rollbackStartedAt; }
    public Instant rolledBackAt() { return rolledBackAt; }
    public Instant failedAt() { return failedAt; }
    public String failureReason() { return failureReason; }

    public enum Status {
        REQUESTED,
        RUNNING,
        COMPLETED,
        FAILED,
        ROLLBACK_REQUESTED,
        ROLLING_BACK,
        ROLLED_BACK,
        ROLLBACK_FAILED,
        EXPIRED
    }
}
