package com.sherwinzeng.mementomed.education.infrastructure.async;

import java.time.Clock;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.sherwinzeng.mementomed.education.domain.migration.MemoryAlgorithmMigration;
import com.sherwinzeng.mementomed.education.domain.migration.MemoryAlgorithmMigrationRepository;

/**
 * Removes completed migration snapshots after the five-day rollback window.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Component
public class MemoryMigrationCleanupJob {
    private static final int CLEANUP_BATCH_SIZE = 100;

    private final MemoryAlgorithmMigrationRepository migrationRepository;
    private final Clock clock;

    public MemoryMigrationCleanupJob(MemoryAlgorithmMigrationRepository migrationRepository, Clock clock) {
        this.migrationRepository = migrationRepository;
        this.clock = clock;
    }

    @Transactional
    @Scheduled(cron = "${memento.medical-education.migration.cleanup-cron:0 15 * * * *}")
    public void cleanup() {
        for (MemoryAlgorithmMigration candidate : migrationRepository.findCompletedBefore(
                clock.instant(),
                CLEANUP_BATCH_SIZE
        )) {
            migrationRepository.findByIdForUpdate(candidate.migrationId()).ifPresent(locked -> {
                if (locked.status() == MemoryAlgorithmMigration.Status.COMPLETED
                        && !locked.rollbackAvailableAt(clock.instant())) {
                    locked.expire(clock.instant());
                    migrationRepository.deletePermanently(locked.migrationId());
                }
            });
        }
    }
}
