package com.sherwinzeng.mementomed.education.domain.memory.conversion;

import java.time.Instant;

import com.sherwinzeng.mementomed.education.domain.memory.MemoryAlgorithmCode;
import com.sherwinzeng.mementomed.education.domain.study.LearnerStudyProgress;

/**
 * Adapter between one algorithm's private state and the canonical conversion snapshot.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface MemoryStateAdapter {
    MemoryAlgorithmCode algorithmCode();

    CanonicalMemorySnapshot exportState(LearnerStudyProgress progress, Instant convertedAt);

    ImportedMemoryState importState(CanonicalMemorySnapshot snapshot);
}
