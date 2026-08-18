package com.sherwinzeng.mementomed.education.domain.memory.conversion;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

import com.sherwinzeng.mementomed.education.domain.memory.MemoryAlgorithmCode;
import com.sherwinzeng.mementomed.education.domain.study.LearnerStudyProgress;

/**
 * Complete state produced by one memory-algorithm conversion.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record MemoryConversionResult(
        MemoryAlgorithmCode sourceAlgorithm,
        MemoryAlgorithmCode targetAlgorithm,
        LearnerStudyProgress.Status status,
        Instant nextReviewAt,
        Instant lastPracticedAt,
        int practiceCount,
        int lapseCount,
        BigDecimal masteryLevel,
        BigDecimal memoryStrength,
        String algorithmStateJson,
        MemoryConversionConfidence confidence,
        MemoryMigrationGuard migrationGuard
) {
    public MemoryConversionResult {
        sourceAlgorithm = Objects.requireNonNull(sourceAlgorithm, "sourceAlgorithm must not be null");
        targetAlgorithm = Objects.requireNonNull(targetAlgorithm, "targetAlgorithm must not be null");
        status = Objects.requireNonNull(status, "status must not be null");
        nextReviewAt = Objects.requireNonNull(nextReviewAt, "nextReviewAt must not be null");
        if (practiceCount < 0) {
            throw new IllegalArgumentException("practiceCount must not be negative");
        }
        if (lapseCount < 0 || lapseCount > practiceCount) {
            throw new IllegalArgumentException("lapseCount must be between 0 and practiceCount");
        }
        masteryLevel = ConversionValueSupport.requireRatio(masteryLevel, "masteryLevel");
        memoryStrength = ConversionValueSupport.requireRatio(memoryStrength, "memoryStrength");
        algorithmStateJson = ConversionJsonSupport.normalize(algorithmStateJson);
        confidence = Objects.requireNonNull(confidence, "confidence must not be null");
        migrationGuard = Objects.requireNonNull(migrationGuard, "migrationGuard must not be null");
    }

    /**
     * Rebuilds the converted aggregate while preserving item identity and historical counters.
     *
     * @param source original learner progress
     * @return progress aggregate using the target algorithm
     */
    public LearnerStudyProgress toProgress(LearnerStudyProgress source) {
        Objects.requireNonNull(source, "source must not be null");
        if (!source.memoryAlgorithmCode().equals(sourceAlgorithm.code())) {
            throw new IllegalArgumentException("source progress algorithm does not match conversion result");
        }
        return LearnerStudyProgress.rehydrate(
                source.learnerId(),
                source.studyItemId(),
                source.studyItemType(),
                targetAlgorithm.code(),
                status,
                nextReviewAt,
                lastPracticedAt,
                practiceCount,
                lapseCount,
                masteryLevel,
                memoryStrength,
                algorithmStateJson
        );
    }
}
