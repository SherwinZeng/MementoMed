package com.sherwinzeng.mementomed.education.domain.migration;

import java.util.Objects;

import com.sherwinzeng.mementomed.education.domain.study.LearnerStudyProgress;

/**
 * Full pre-conversion progress snapshot retained for the five-day rollback window.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record MemoryMigrationSnapshot(
        String snapshotId,
        String migrationId,
        int itemSequence,
        LearnerStudyProgress sourceProgress
) {
    public MemoryMigrationSnapshot {
        Objects.requireNonNull(snapshotId, "snapshotId must not be null");
        Objects.requireNonNull(migrationId, "migrationId must not be null");
        Objects.requireNonNull(sourceProgress, "sourceProgress must not be null");
        if (snapshotId.isBlank() || migrationId.isBlank()) {
            throw new IllegalArgumentException("snapshotId and migrationId must not be blank");
        }
        if (itemSequence < 0) {
            throw new IllegalArgumentException("itemSequence must not be negative");
        }
    }

    public static MemoryMigrationSnapshot capture(
            String migrationId,
            int itemSequence,
            LearnerStudyProgress sourceProgress
    ) {
        return new MemoryMigrationSnapshot(
                migrationId + ":" + itemSequence,
                migrationId,
                itemSequence,
                sourceProgress
        );
    }
}
