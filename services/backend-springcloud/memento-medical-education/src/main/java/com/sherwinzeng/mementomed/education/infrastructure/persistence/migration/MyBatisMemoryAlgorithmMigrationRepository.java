package com.sherwinzeng.mementomed.education.infrastructure.persistence.migration;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sherwinzeng.mementomed.education.domain.memory.MemoryAlgorithmCode;
import com.sherwinzeng.mementomed.education.domain.migration.MemoryAlgorithmMigration;
import com.sherwinzeng.mementomed.education.domain.migration.MemoryAlgorithmMigrationRepository;
import com.sherwinzeng.mementomed.education.domain.migration.MemoryMigrationSnapshot;
import com.sherwinzeng.mementomed.education.domain.study.LearnerStudyProgress;
import com.sherwinzeng.mementomed.education.domain.study.StudyItemType;

/**
 * MyBatis-Plus repository for reversible memory-algorithm migrations.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Repository
public class MyBatisMemoryAlgorithmMigrationRepository implements MemoryAlgorithmMigrationRepository {
    private final MemoryAlgorithmMigrationMapper migrationMapper;
    private final MemoryMigrationSnapshotMapper snapshotMapper;

    public MyBatisMemoryAlgorithmMigrationRepository(
            MemoryAlgorithmMigrationMapper migrationMapper,
            MemoryMigrationSnapshotMapper snapshotMapper
    ) {
        this.migrationMapper = Objects.requireNonNull(migrationMapper, "migrationMapper must not be null");
        this.snapshotMapper = Objects.requireNonNull(snapshotMapper, "snapshotMapper must not be null");
    }

    @Override
    public Optional<MemoryAlgorithmMigration> findByIdAndLearnerId(String migrationId, Long learnerId) {
        return Optional.ofNullable(migrationMapper.selectOne(
                new LambdaQueryWrapper<MemoryAlgorithmMigrationEntity>()
                        .eq(MemoryAlgorithmMigrationEntity::getMigrationId, migrationId)
                        .eq(MemoryAlgorithmMigrationEntity::getLearnerId, learnerId)
        )).map(this::toDomain);
    }

    @Override
    public Optional<MemoryAlgorithmMigration> findByIdForUpdate(String migrationId) {
        return Optional.ofNullable(migrationMapper.selectOne(
                new LambdaQueryWrapper<MemoryAlgorithmMigrationEntity>()
                        .eq(MemoryAlgorithmMigrationEntity::getMigrationId, migrationId)
                        .last("FOR UPDATE")
        )).map(this::toDomain);
    }

    @Override
    public Optional<MemoryAlgorithmMigration> findLatestByLearnerIdForUpdate(Long learnerId) {
        return Optional.ofNullable(migrationMapper.selectOne(
                new LambdaQueryWrapper<MemoryAlgorithmMigrationEntity>()
                        .eq(MemoryAlgorithmMigrationEntity::getLearnerId, learnerId)
                        .orderByDesc(MemoryAlgorithmMigrationEntity::getRequestedAt)
                        .last("LIMIT 1 FOR UPDATE")
        )).map(this::toDomain);
    }

    @Override
    public List<MemoryAlgorithmMigration> findPending(int limit) {
        if (limit <= 0) {
            throw new IllegalArgumentException("limit must be positive");
        }
        return migrationMapper.selectList(
                        new LambdaQueryWrapper<MemoryAlgorithmMigrationEntity>()
                                .in(
                                        MemoryAlgorithmMigrationEntity::getStatus,
                                        MemoryAlgorithmMigration.Status.REQUESTED.name(),
                                        MemoryAlgorithmMigration.Status.ROLLBACK_REQUESTED.name()
                                )
                                .orderByAsc(MemoryAlgorithmMigrationEntity::getRequestedAt)
                                .last("LIMIT " + limit)
                ).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<MemoryAlgorithmMigration> findCompletedBefore(Instant rollbackDeadline, int limit) {
        if (limit <= 0) {
            throw new IllegalArgumentException("limit must be positive");
        }
        return migrationMapper.selectList(
                        new LambdaQueryWrapper<MemoryAlgorithmMigrationEntity>()
                                .eq(
                                        MemoryAlgorithmMigrationEntity::getStatus,
                                        MemoryAlgorithmMigration.Status.COMPLETED.name()
                                )
                                .lt(MemoryAlgorithmMigrationEntity::getRollbackDeadlineAt, rollbackDeadline)
                                .orderByAsc(MemoryAlgorithmMigrationEntity::getRollbackDeadlineAt)
                                .last("LIMIT " + limit)
                ).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public MemoryAlgorithmMigration save(MemoryAlgorithmMigration migration) {
        MemoryAlgorithmMigrationEntity entity = toEntity(migration);
        if (migrationMapper.selectById(migration.migrationId()) == null) {
            migrationMapper.insert(entity);
        } else {
            migrationMapper.updateById(entity);
        }
        return migration;
    }

    @Override
    public void saveSnapshot(MemoryMigrationSnapshot snapshot) {
        MemoryMigrationSnapshotEntity entity = toEntity(snapshot);
        if (snapshotMapper.selectById(snapshot.snapshotId()) == null) {
            snapshotMapper.insert(entity);
        } else {
            snapshotMapper.updateById(entity);
        }
    }

    @Override
    public List<MemoryMigrationSnapshot> findSnapshots(String migrationId) {
        return snapshotMapper.selectList(
                        new LambdaQueryWrapper<MemoryMigrationSnapshotEntity>()
                                .eq(MemoryMigrationSnapshotEntity::getMigrationId, migrationId)
                                .orderByAsc(MemoryMigrationSnapshotEntity::getItemSequence)
                ).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public void deletePermanently(String migrationId) {
        snapshotMapper.delete(
                new LambdaQueryWrapper<MemoryMigrationSnapshotEntity>()
                        .eq(MemoryMigrationSnapshotEntity::getMigrationId, migrationId)
        );
        migrationMapper.deleteById(migrationId);
    }

    private MemoryAlgorithmMigration toDomain(MemoryAlgorithmMigrationEntity entity) {
        return MemoryAlgorithmMigration.rehydrate(
                entity.getMigrationId(),
                entity.getLearnerId(),
                MemoryAlgorithmCode.fromCode(entity.getSourceAlgorithmCode()),
                MemoryAlgorithmCode.fromCode(entity.getTargetAlgorithmCode()),
                MemoryAlgorithmMigration.Status.valueOf(entity.getStatus()),
                entity.getTotalItemCount(),
                entity.getMigratedItemCount(),
                entity.getRestoredItemCount(),
                entity.getRequestedAt(),
                entity.getStartedAt(),
                entity.getCompletedAt(),
                entity.getRollbackDeadlineAt(),
                entity.getRollbackStartedAt(),
                entity.getRolledBackAt(),
                entity.getFailedAt(),
                entity.getFailureReason()
        );
    }

    private MemoryAlgorithmMigrationEntity toEntity(MemoryAlgorithmMigration migration) {
        MemoryAlgorithmMigrationEntity entity = new MemoryAlgorithmMigrationEntity();
        entity.setMigrationId(migration.migrationId());
        entity.setLearnerId(migration.learnerId());
        entity.setSourceAlgorithmCode(migration.sourceAlgorithm().code());
        entity.setTargetAlgorithmCode(migration.targetAlgorithm().code());
        entity.setStatus(migration.status().name());
        entity.setTotalItemCount(migration.totalItemCount());
        entity.setMigratedItemCount(migration.migratedItemCount());
        entity.setRestoredItemCount(migration.restoredItemCount());
        entity.setRequestedAt(migration.requestedAt());
        entity.setStartedAt(migration.startedAt());
        entity.setCompletedAt(migration.completedAt());
        entity.setRollbackDeadlineAt(migration.rollbackDeadlineAt());
        entity.setRollbackStartedAt(migration.rollbackStartedAt());
        entity.setRolledBackAt(migration.rolledBackAt());
        entity.setFailedAt(migration.failedAt());
        entity.setFailureReason(migration.failureReason());
        return entity;
    }

    private MemoryMigrationSnapshot toDomain(MemoryMigrationSnapshotEntity entity) {
        LearnerStudyProgress source = LearnerStudyProgress.rehydrate(
                entity.getLearnerId(),
                entity.getStudyItemId(),
                StudyItemType.fromCode(entity.getStudyItemType()),
                entity.getMemoryAlgorithmCode(),
                LearnerStudyProgress.Status.valueOf(entity.getProgressStatus()),
                entity.getNextReviewAt(),
                entity.getLastPracticedAt(),
                entity.getPracticeCount(),
                entity.getLapseCount(),
                entity.getMasteryLevel(),
                entity.getMemoryStrength(),
                entity.getAlgorithmStateJson()
        );
        return new MemoryMigrationSnapshot(
                entity.getSnapshotId(),
                entity.getMigrationId(),
                entity.getItemSequence(),
                source
        );
    }

    private MemoryMigrationSnapshotEntity toEntity(MemoryMigrationSnapshot snapshot) {
        LearnerStudyProgress source = snapshot.sourceProgress();
        MemoryMigrationSnapshotEntity entity = new MemoryMigrationSnapshotEntity();
        entity.setSnapshotId(snapshot.snapshotId());
        entity.setMigrationId(snapshot.migrationId());
        entity.setItemSequence(snapshot.itemSequence());
        entity.setLearnerId(source.learnerId());
        entity.setStudyItemId(source.studyItemId());
        entity.setStudyItemType(source.studyItemType().code());
        entity.setMemoryAlgorithmCode(source.memoryAlgorithmCode());
        entity.setProgressStatus(source.status().name());
        entity.setNextReviewAt(source.nextReviewAt());
        entity.setLastPracticedAt(source.lastPracticedAt());
        entity.setPracticeCount(source.practiceCount());
        entity.setLapseCount(source.lapseCount());
        entity.setMasteryLevel(source.masteryLevel());
        entity.setMemoryStrength(source.memoryStrength());
        entity.setAlgorithmStateJson(source.algorithmStateJson());
        return entity;
    }
}
