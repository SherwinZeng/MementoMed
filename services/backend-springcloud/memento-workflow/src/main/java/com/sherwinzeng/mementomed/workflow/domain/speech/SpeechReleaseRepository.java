package com.sherwinzeng.mementomed.workflow.domain.speech;

import java.util.List;
import java.util.Optional;

/**
 * Repository for versioned speech release aggregates and their active publication pointer.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface SpeechReleaseRepository {
    Optional<SpeechRelease> findByReleaseVersion(String releaseVersion);

    Optional<SpeechRelease> findByIdForUpdate(String releaseId);

    List<String> findVerificationCandidates(int limit);

    void insert(SpeechRelease release);

    void update(SpeechRelease release, long expectedVersion);

    void activate(String channel, String releaseId);
}
