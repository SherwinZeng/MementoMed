package com.sherwinzeng.mementomed.education.domain.migration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.Test;

import com.sherwinzeng.mementomed.education.domain.memory.MemoryAlgorithmCode;

class MemoryAlgorithmMigrationTest {
    private static final Instant REQUESTED_AT = Instant.parse("2026-08-17T04:00:00Z");

    @Test
    void supportsQueuedMigrationAndAsynchronousRollbackStateTransitions() {
        MemoryAlgorithmMigration migration = migration();
        migration.start(2, REQUESTED_AT.plusSeconds(1));
        migration.recordMigratedItem();
        migration.recordMigratedItem();
        migration.complete(REQUESTED_AT.plusSeconds(2));

        Instant rollbackAt = REQUESTED_AT.plus(Duration.ofDays(4));
        migration.requestRollback(rollbackAt);
        migration.beginRollback(rollbackAt);
        migration.recordRestoredItem();
        migration.recordRestoredItem();
        migration.completeRollback(rollbackAt.plusSeconds(1));

        assertThat(migration.status()).isEqualTo(MemoryAlgorithmMigration.Status.ROLLED_BACK);
        assertThat(migration.restoredItemCount()).isEqualTo(2);
    }

    @Test
    void refusesRollbackAfterTheInclusiveFiveDayWindow() {
        MemoryAlgorithmMigration migration = migration();
        migration.start(0, REQUESTED_AT);
        migration.complete(REQUESTED_AT);

        assertThatThrownBy(() -> migration.requestRollback(
                REQUESTED_AT.plus(Duration.ofDays(5)).plusMillis(1)
        )).isInstanceOf(IllegalStateException.class);
    }

    private MemoryAlgorithmMigration migration() {
        return MemoryAlgorithmMigration.request(
                "migration-1",
                1L,
                MemoryAlgorithmCode.FSRS,
                MemoryAlgorithmCode.SM2,
                REQUESTED_AT
        );
    }
}
