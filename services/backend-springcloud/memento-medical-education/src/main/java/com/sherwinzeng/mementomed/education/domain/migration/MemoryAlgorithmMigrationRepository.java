package com.sherwinzeng.mementomed.education.domain.migration;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Repository contract for reversible memory-algorithm migrations and snapshots.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface MemoryAlgorithmMigrationRepository {
    Optional<MemoryAlgorithmMigration> findByIdAndLearnerId(String migrationId, Long learnerId);

    Optional<MemoryAlgorithmMigration> findByIdForUpdate(String migrationId);

    Optional<MemoryAlgorithmMigration> findLatestByLearnerIdForUpdate(Long learnerId);

    List<MemoryAlgorithmMigration> findPending(int limit);

    List<MemoryAlgorithmMigration> findCompletedBefore(Instant rollbackDeadline, int limit);

    MemoryAlgorithmMigration save(MemoryAlgorithmMigration migration);

    void saveSnapshot(MemoryMigrationSnapshot snapshot);

    List<MemoryMigrationSnapshot> findSnapshots(String migrationId);

    void deletePermanently(String migrationId);
}
