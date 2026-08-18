package com.sherwinzeng.mementomed.education.application.migration;

import java.time.Clock;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.HashSet;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sherwinzeng.mementomed.education.application.common.EducationNotFoundException;
import com.sherwinzeng.mementomed.education.domain.memory.MemoryAlgorithmCode;
import com.sherwinzeng.mementomed.education.domain.memory.conversion.MemoryAlgorithmConversionService;
import com.sherwinzeng.mementomed.education.domain.migration.MemoryAlgorithmMigration;
import com.sherwinzeng.mementomed.education.domain.migration.MemoryAlgorithmMigrationRepository;
import com.sherwinzeng.mementomed.education.domain.migration.MemoryMigrationSnapshot;
import com.sherwinzeng.mementomed.education.domain.plan.LearnerStudyPlan;
import com.sherwinzeng.mementomed.education.domain.plan.LearnerStudyPlanRepository;
import com.sherwinzeng.mementomed.education.domain.study.LearnerStudyProgress;
import com.sherwinzeng.mementomed.education.domain.study.LearnerStudyProgressRepository;

/**
 * Transactional worker that converts or restores all progress rows for one learner.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Service
public class MemoryAlgorithmMigrationProcessor {
    private final LearnerStudyPlanRepository studyPlanRepository;
    private final LearnerStudyProgressRepository progressRepository;
    private final MemoryAlgorithmMigrationRepository migrationRepository;
    private final MemoryAlgorithmConversionService conversionService;
    private final Clock clock;

    public MemoryAlgorithmMigrationProcessor(
            LearnerStudyPlanRepository studyPlanRepository,
            LearnerStudyProgressRepository progressRepository,
            MemoryAlgorithmMigrationRepository migrationRepository,
            MemoryAlgorithmConversionService conversionService,
            Clock clock
    ) {
        this.studyPlanRepository = Objects.requireNonNull(studyPlanRepository, "studyPlanRepository must not be null");
        this.progressRepository = Objects.requireNonNull(progressRepository, "progressRepository must not be null");
        this.migrationRepository = Objects.requireNonNull(migrationRepository, "migrationRepository must not be null");
        this.conversionService = Objects.requireNonNull(conversionService, "conversionService must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    @Transactional
    public void process(String migrationId, Long learnerId) {
        LearnerStudyPlan plan = studyPlanRepository.findByLearnerIdForUpdate(learnerId)
                .orElseThrow(() -> new EducationNotFoundException("Study plan does not exist"));
        MemoryAlgorithmMigration migration = migrationRepository.findByIdForUpdate(migrationId)
                .filter(candidate -> candidate.learnerId().equals(learnerId))
                .orElseThrow(() -> new EducationNotFoundException("Memory-algorithm migration does not exist"));
        if (migration.status() == MemoryAlgorithmMigration.Status.REQUESTED) {
            migrate(plan, migration);
        } else if (migration.status() == MemoryAlgorithmMigration.Status.ROLLBACK_REQUESTED) {
            rollback(plan, migration);
        }
    }

    private void migrate(LearnerStudyPlan plan, MemoryAlgorithmMigration migration) {
        if (plan.memoryAlgorithm() != migration.sourceAlgorithm()) {
            throw new IllegalStateException("Study plan memory algorithm changed before migration started");
        }
        Instant now = clock.instant();
        List<LearnerStudyProgress> progressRows = progressRepository.findAllByLearnerIdForUpdate(plan.learnerId());
        migration.start(progressRows.size(), now);
        for (int sequence = 0; sequence < progressRows.size(); sequence++) {
            LearnerStudyProgress source = progressRows.get(sequence);
            migrationRepository.saveSnapshot(MemoryMigrationSnapshot.capture(
                    migration.migrationId(),
                    sequence,
                    source
            ));
            LearnerStudyProgress converted = conversionService.convert(
                    source,
                    migration.targetAlgorithm(),
                    now
            ).toProgress(source);
            progressRepository.save(converted);
            migration.recordMigratedItem();
        }
        plan.changeMemoryAlgorithm(migration.targetAlgorithm(), now);
        studyPlanRepository.save(plan);
        migration.complete(now);
        migrationRepository.save(migration);
    }

    private void rollback(LearnerStudyPlan plan, MemoryAlgorithmMigration migration) {
        if (plan.memoryAlgorithm() != migration.targetAlgorithm()) {
            throw new IllegalStateException("Study plan no longer uses the migration target algorithm");
        }
        Instant now = clock.instant();
        migration.beginRollback(now);
        List<MemoryMigrationSnapshot> snapshots = migrationRepository.findSnapshots(migration.migrationId());
        if (snapshots.size() != migration.migratedItemCount()) {
            throw new IllegalStateException("Migration rollback snapshots are incomplete");
        }
        Map<ProgressKey, LearnerStudyProgress> currentProgress = indexProgress(
                progressRepository.findAllByLearnerIdForUpdate(plan.learnerId())
        );
        Set<ProgressKey> snapshottedKeys = new HashSet<>();
        for (MemoryMigrationSnapshot snapshot : snapshots) {
            LearnerStudyProgress source = snapshot.sourceProgress();
            ProgressKey progressKey = ProgressKey.from(source);
            snapshottedKeys.add(progressKey);
            LearnerStudyProgress current = currentProgress.get(progressKey);
            LearnerStudyProgress restored = restoreWithoutLosingNewPractice(source, current, now);
            progressRepository.save(restored);
            migration.recordRestoredItem();
        }
        for (Map.Entry<ProgressKey, LearnerStudyProgress> entry : currentProgress.entrySet()) {
            if (!snapshottedKeys.contains(entry.getKey())) {
                LearnerStudyProgress current = entry.getValue();
                MemoryAlgorithmCode sourceAlgorithm = migration.sourceAlgorithm();
                LearnerStudyProgress restored = current.memoryAlgorithmCode().equals(sourceAlgorithm.code())
                        ? current
                        : conversionService.convert(current, sourceAlgorithm, now).toProgress(current);
                progressRepository.save(restored);
            }
        }
        plan.changeMemoryAlgorithm(migration.sourceAlgorithm(), now);
        studyPlanRepository.save(plan);
        migration.completeRollback(now);
        migrationRepository.save(migration);
    }

    private LearnerStudyProgress restoreWithoutLosingNewPractice(
            LearnerStudyProgress source,
            LearnerStudyProgress current,
            Instant now
    ) {
        if (current == null || samePracticeHistory(source, current)) {
            return source;
        }
        MemoryAlgorithmCode sourceAlgorithm = MemoryAlgorithmCode.fromCode(source.memoryAlgorithmCode());
        if (current.memoryAlgorithmCode().equals(sourceAlgorithm.code())) {
            return current;
        }
        return conversionService.convert(current, sourceAlgorithm, now).toProgress(current);
    }

    private boolean samePracticeHistory(LearnerStudyProgress source, LearnerStudyProgress current) {
        return source.practiceCount() == current.practiceCount()
                && source.lapseCount() == current.lapseCount()
                && Objects.equals(source.lastPracticedAt(), current.lastPracticedAt());
    }

    private Map<ProgressKey, LearnerStudyProgress> indexProgress(List<LearnerStudyProgress> rows) {
        Map<ProgressKey, LearnerStudyProgress> indexed = new HashMap<>();
        rows.forEach(progress -> indexed.put(ProgressKey.from(progress), progress));
        return indexed;
    }

    private record ProgressKey(Long itemId, String itemType) {
        static ProgressKey from(LearnerStudyProgress progress) {
            return new ProgressKey(progress.studyItemId(), progress.studyItemType().code());
        }
    }
}
