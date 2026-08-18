package com.sherwinzeng.mementomed.education.application.migration;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sherwinzeng.mementomed.education.application.common.EducationConflictException;
import com.sherwinzeng.mementomed.education.application.common.EducationNotFoundException;
import com.sherwinzeng.mementomed.education.domain.memory.MemoryAlgorithmCode;
import com.sherwinzeng.mementomed.education.domain.migration.MemoryAlgorithmMigration;
import com.sherwinzeng.mementomed.education.domain.migration.MemoryAlgorithmMigrationRepository;
import com.sherwinzeng.mementomed.education.domain.plan.LearnerStudyPlan;
import com.sherwinzeng.mementomed.education.domain.plan.LearnerStudyPlanRepository;

/**
 * Accepts asynchronous migration and rollback requests for an authenticated learner.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Service
public class MemoryAlgorithmMigrationApplicationService {
    private final LearnerStudyPlanRepository studyPlanRepository;
    private final MemoryAlgorithmMigrationRepository migrationRepository;
    private final Clock clock;

    public MemoryAlgorithmMigrationApplicationService(
            LearnerStudyPlanRepository studyPlanRepository,
            MemoryAlgorithmMigrationRepository migrationRepository,
            Clock clock
    ) {
        this.studyPlanRepository = Objects.requireNonNull(studyPlanRepository, "studyPlanRepository must not be null");
        this.migrationRepository = Objects.requireNonNull(migrationRepository, "migrationRepository must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    @Transactional
    public MemoryAlgorithmMigrationView request(Long learnerId, MemoryAlgorithmCode targetAlgorithm) {
        Instant now = clock.instant();
        LearnerStudyPlan plan = studyPlanRepository.findByLearnerIdForUpdate(learnerId)
                .orElseThrow(() -> new EducationNotFoundException("Study plan does not exist"));
        if (plan.memoryAlgorithm() == targetAlgorithm) {
            throw new EducationConflictException("The study plan already uses the requested memory algorithm");
        }
        migrationRepository.findLatestByLearnerIdForUpdate(learnerId).ifPresent(latest -> {
            if (latest.blocksAnotherMigration(now)) {
                throw new EducationConflictException("Another memory-algorithm migration is still active");
            }
        });
        MemoryAlgorithmMigration migration = MemoryAlgorithmMigration.request(
                UUID.randomUUID().toString(),
                learnerId,
                plan.memoryAlgorithm(),
                targetAlgorithm,
                now
        );
        return MemoryAlgorithmMigrationView.from(migrationRepository.save(migration), now);
    }

    @Transactional(readOnly = true)
    public MemoryAlgorithmMigrationView find(Long learnerId, String migrationId) {
        Instant now = clock.instant();
        MemoryAlgorithmMigration migration = migrationRepository.findByIdAndLearnerId(migrationId, learnerId)
                .orElseThrow(() -> new EducationNotFoundException("Memory-algorithm migration does not exist"));
        return MemoryAlgorithmMigrationView.from(migration, now);
    }

    @Transactional
    public MemoryAlgorithmMigrationView requestRollback(Long learnerId, String migrationId) {
        Instant now = clock.instant();
        studyPlanRepository.findByLearnerIdForUpdate(learnerId)
                .orElseThrow(() -> new EducationNotFoundException("Study plan does not exist"));
        MemoryAlgorithmMigration migration = migrationRepository.findByIdForUpdate(migrationId)
                .filter(candidate -> candidate.learnerId().equals(learnerId))
                .orElseThrow(() -> new EducationNotFoundException("Memory-algorithm migration does not exist"));
        try {
            migration.requestRollback(now);
        } catch (IllegalStateException ex) {
            throw new EducationConflictException(ex.getMessage());
        }
        return MemoryAlgorithmMigrationView.from(migrationRepository.save(migration), now);
    }

    @Transactional
    public void markFailed(String migrationId, Long learnerId, boolean rollback, String failureReason) {
        Instant now = clock.instant();
        studyPlanRepository.findByLearnerIdForUpdate(learnerId)
                .orElseThrow(() -> new EducationNotFoundException("Study plan does not exist"));
        MemoryAlgorithmMigration migration = migrationRepository.findByIdForUpdate(migrationId)
                .filter(candidate -> candidate.learnerId().equals(learnerId))
                .orElseThrow(() -> new EducationNotFoundException("Memory-algorithm migration does not exist"));
        String boundedReason = failureReason == null ? "Unknown migration failure" : failureReason;
        if (boundedReason.length() > 1000) {
            boundedReason = boundedReason.substring(0, 1000);
        }
        if (rollback) {
            migration.failRollback(now, boundedReason);
        } else {
            migration.fail(now, boundedReason);
        }
        migrationRepository.save(migration);
    }
}
