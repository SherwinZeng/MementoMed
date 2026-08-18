package com.sherwinzeng.mementomed.education.domain.memory.conversion;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

import com.sherwinzeng.mementomed.education.domain.memory.MemoryAlgorithmCode;

/**
 * Algorithm-neutral memory snapshot used as the conversion boundary.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param sourceAlgorithm algorithm that produced the original private state
 * @param sourceVersion source state version used for audit and compatibility decisions
 * @param scheduledInterval full interval assigned by the source algorithm
 * @param normalizedDifficulty normalized difficulty in [0, 1], where 1 is hardest
 * @param estimatedRetention estimated recall probability in [0, 1]
 * @param lastRating normalized latest rating from 1 (again) to 4 (easy)
 * @param masteryLevel common mastery ratio retained from learner progress
 * @param memoryStrength common memory-strength ratio retained from learner progress
 * @param practiceCount completed practice count
 * @param lapseCount failed recall count
 * @param lastPracticedAt latest completed practice time
 * @param nextReviewAt next review time assigned by the source algorithm
 * @param confidence confidence based on the source state available to the adapter
 */
public record CanonicalMemorySnapshot(
        MemoryAlgorithmCode sourceAlgorithm,
        String sourceVersion,
        Duration scheduledInterval,
        double normalizedDifficulty,
        double estimatedRetention,
        int lastRating,
        BigDecimal masteryLevel,
        BigDecimal memoryStrength,
        int practiceCount,
        int lapseCount,
        Instant lastPracticedAt,
        Instant nextReviewAt,
        MemoryConversionConfidence confidence
) {
    public CanonicalMemorySnapshot {
        sourceAlgorithm = Objects.requireNonNull(sourceAlgorithm, "sourceAlgorithm must not be null");
        sourceVersion = requireNotBlank(sourceVersion, "sourceVersion");
        scheduledInterval = requireNonNegative(scheduledInterval, "scheduledInterval");
        normalizedDifficulty = requireRatio(normalizedDifficulty, "normalizedDifficulty");
        estimatedRetention = requireRatio(estimatedRetention, "estimatedRetention");
        if (lastRating < 1 || lastRating > 4) {
            throw new IllegalArgumentException("lastRating must be between 1 and 4");
        }
        masteryLevel = ConversionValueSupport.requireRatio(masteryLevel, "masteryLevel");
        memoryStrength = ConversionValueSupport.requireRatio(memoryStrength, "memoryStrength");
        if (practiceCount < 0) {
            throw new IllegalArgumentException("practiceCount must not be negative");
        }
        if (lapseCount < 0 || lapseCount > practiceCount) {
            throw new IllegalArgumentException("lapseCount must be between 0 and practiceCount");
        }
        nextReviewAt = Objects.requireNonNull(nextReviewAt, "nextReviewAt must not be null");
        confidence = Objects.requireNonNull(confidence, "confidence must not be null");
    }

    private static String requireNotBlank(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value;
    }

    private static Duration requireNonNegative(Duration value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        if (value.isNegative()) {
            throw new IllegalArgumentException(fieldName + " must not be negative");
        }
        return value;
    }

    private static double requireRatio(double value, String fieldName) {
        if (!Double.isFinite(value) || value < 0.0 || value > 1.0) {
            throw new IllegalArgumentException(fieldName + " must be between 0 and 1");
        }
        return value;
    }
}
