package com.sherwinzeng.mementomed.education.application.migration;

import java.time.Instant;

import com.sherwinzeng.mementomed.education.domain.migration.MemoryAlgorithmMigration;

/**
 * Learner-facing state of one reversible memory-algorithm migration.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record MemoryAlgorithmMigrationView(
        String migrationId,
        String sourceAlgorithm,
        String targetAlgorithm,
        String status,
        int totalItemCount,
        int migratedItemCount,
        int restoredItemCount,
        Instant requestedAt,
        Instant completedAt,
        Instant rollbackDeadlineAt,
        boolean rollbackAvailable,
        String failureReason
) {
    public static MemoryAlgorithmMigrationView from(MemoryAlgorithmMigration migration, Instant now) {
        return new MemoryAlgorithmMigrationView(
                migration.migrationId(),
                migration.sourceAlgorithm().code(),
                migration.targetAlgorithm().code(),
                migration.status().name(),
                migration.totalItemCount(),
                migration.migratedItemCount(),
                migration.restoredItemCount(),
                migration.requestedAt(),
                migration.completedAt(),
                migration.rollbackDeadlineAt(),
                migration.rollbackAvailableAt(now),
                migration.failureReason()
        );
    }
}
