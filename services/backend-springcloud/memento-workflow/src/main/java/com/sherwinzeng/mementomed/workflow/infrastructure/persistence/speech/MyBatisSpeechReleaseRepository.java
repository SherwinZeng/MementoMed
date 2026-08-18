package com.sherwinzeng.mementomed.workflow.infrastructure.persistence.speech;

import java.time.Clock;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechRelease;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechReleaseRepository;

/**
 * MyBatis repository for versioned speech release aggregates.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Repository
public class MyBatisSpeechReleaseRepository implements SpeechReleaseRepository {
    private final SpeechReleaseMapper mapper;
    private final Clock clock;

    @Autowired
    public MyBatisSpeechReleaseRepository(SpeechReleaseMapper mapper, Clock clock) {
        this.mapper = mapper;
        this.clock = clock;
    }

    @Override
    public Optional<SpeechRelease> findByReleaseVersion(String releaseVersion) {
        LambdaQueryWrapper<SpeechReleaseEntity> query = new LambdaQueryWrapper<>();
        query.eq(SpeechReleaseEntity::getReleaseVersion, releaseVersion).last("LIMIT 1");
        return Optional.ofNullable(mapper.selectOne(query)).map(SpeechPersistenceConverter::toDomain);
    }

    @Override
    public Optional<SpeechRelease> findByIdForUpdate(String releaseId) {
        return Optional.ofNullable(mapper.selectByIdForUpdate(releaseId))
                .map(SpeechPersistenceConverter::toDomain);
    }

    @Override
    public List<String> findVerificationCandidates(int limit) {
        LambdaQueryWrapper<SpeechReleaseEntity> query = new LambdaQueryWrapper<>();
        query.select(SpeechReleaseEntity::getReleaseId)
                .eq(SpeechReleaseEntity::getReleaseStatus, "VERIFYING")
                .orderByAsc(SpeechReleaseEntity::getUpdatedAt)
                .last("LIMIT " + Math.max(1, limit));
        return mapper.selectList(query).stream().map(SpeechReleaseEntity::getReleaseId).toList();
    }

    @Override
    public void insert(SpeechRelease release) {
        if (mapper.insert(SpeechPersistenceConverter.toEntity(release)) != 1) {
            throw new IllegalStateException("Failed to insert speech release: " + release.releaseId());
        }
    }

    @Override
    public void update(SpeechRelease release, long expectedVersion) {
        if (mapper.updateOptimistically(SpeechPersistenceConverter.toEntity(release), expectedVersion) != 1) {
            throw new IllegalStateException("Speech release was concurrently modified: " + release.releaseId());
        }
    }

    @Override
    public void activate(String channel, String releaseId) {
        mapper.upsertActiveRelease(channel, releaseId, clock.instant());
    }
}
