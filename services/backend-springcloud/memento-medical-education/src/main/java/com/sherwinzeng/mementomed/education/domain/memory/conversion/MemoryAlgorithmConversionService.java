package com.sherwinzeng.mementomed.education.domain.memory.conversion;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

import org.springframework.stereotype.Service;

import com.sherwinzeng.mementomed.education.domain.memory.MemoryAlgorithmCode;
import com.sherwinzeng.mementomed.education.domain.study.LearnerStudyProgress;

/**
 * Domain service that converts memory state through one canonical representation.
 *
 * <p>The service deliberately avoids pairwise converters. Adding an algorithm requires one adapter
 * that exports and imports canonical state, while the conservative policy remains shared.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Service
public class MemoryAlgorithmConversionService {
    private final MemoryStateAdapterRegistry adapterRegistry;
    private final ConservativeMemoryConversionPolicy conservativePolicy;

    public MemoryAlgorithmConversionService(
            MemoryStateAdapterRegistry adapterRegistry,
            ConservativeMemoryConversionPolicy conservativePolicy
    ) {
        this.adapterRegistry = Objects.requireNonNull(adapterRegistry, "adapterRegistry must not be null");
        this.conservativePolicy = Objects.requireNonNull(
                conservativePolicy,
                "conservativePolicy must not be null"
        );
    }

    public MemoryConversionResult convert(
            LearnerStudyProgress source,
            MemoryAlgorithmCode targetAlgorithm,
            Instant convertedAt
    ) {
        Objects.requireNonNull(source, "source must not be null");
        Objects.requireNonNull(targetAlgorithm, "targetAlgorithm must not be null");
        Objects.requireNonNull(convertedAt, "convertedAt must not be null");
        MemoryAlgorithmCode sourceAlgorithm = MemoryAlgorithmCode.fromCode(source.memoryAlgorithmCode());
        if (sourceAlgorithm == targetAlgorithm) {
            return unchanged(source, sourceAlgorithm);
        }

        CanonicalMemorySnapshot snapshot = adapterRegistry.resolve(sourceAlgorithm).exportState(source, convertedAt);
        ImportedMemoryState importedState = adapterRegistry.resolve(targetAlgorithm).importState(snapshot);
        return conservativePolicy.apply(source, targetAlgorithm, snapshot, importedState, convertedAt);
    }

    private MemoryConversionResult unchanged(
            LearnerStudyProgress source,
            MemoryAlgorithmCode algorithmCode
    ) {
        return new MemoryConversionResult(
                algorithmCode,
                algorithmCode,
                source.status(),
                source.nextReviewAt(),
                source.lastPracticedAt(),
                source.practiceCount(),
                source.lapseCount(),
                source.masteryLevel(),
                source.memoryStrength(),
                source.algorithmStateJson(),
                MemoryConversionConfidence.HIGH,
                new MemoryMigrationGuard(0, Duration.ZERO)
        );
    }
}
