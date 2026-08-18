package com.sherwinzeng.mementomed.education.domain.memory.conversion;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

import com.sherwinzeng.mementomed.education.domain.memory.MemoryAlgorithmCode;
import com.sherwinzeng.mementomed.education.domain.study.LearnerStudyProgress;

/**
 * Shared value normalization for memory-state adapters.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
final class ConversionValueSupport {
    private ConversionValueSupport() {
    }

    static BigDecimal requireRatio(BigDecimal value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        if (value.compareTo(BigDecimal.ZERO) < 0 || value.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException(fieldName + " must be between 0 and 1");
        }
        return value.stripTrailingZeros();
    }

    static BigDecimal discounted(BigDecimal value, MemoryConversionConfidence confidence) {
        double factor = switch (confidence) {
            case HIGH -> 1.0;
            case MEDIUM -> 0.95;
            case LOW -> 0.85;
        };
        return ratio(value.doubleValue() * factor);
    }

    static BigDecimal ratio(double value) {
        double clamped = clamp(value, 0.0, 1.0);
        return BigDecimal.valueOf(clamped).setScale(4, RoundingMode.HALF_UP).stripTrailingZeros();
    }

    static double clamp(double value, double minimum, double maximum) {
        if (!Double.isFinite(value)) {
            return minimum;
        }
        return Math.max(minimum, Math.min(maximum, value));
    }

    static double round(double value) {
        return BigDecimal.valueOf(value).setScale(4, RoundingMode.HALF_UP).doubleValue();
    }

    static Duration deriveScheduledInterval(LearnerStudyProgress progress) {
        Instant anchor = progress.lastPracticedAt();
        if (anchor == null || !progress.nextReviewAt().isAfter(anchor)) {
            return Duration.ZERO;
        }
        return Duration.between(anchor, progress.nextReviewAt());
    }

    static CanonicalMemorySnapshot fallbackSnapshot(
            MemoryAlgorithmCode sourceAlgorithm,
            LearnerStudyProgress progress
    ) {
        double difficulty = progress.lapseCount() == 0 ? 0.65 : 0.8;
        int rating = progress.lapseCount() == 0 ? 3 : 2;
        return new CanonicalMemorySnapshot(
                sourceAlgorithm,
                "common-progress-v1",
                deriveScheduledInterval(progress),
                difficulty,
                Math.min(0.9, progress.memoryStrength().doubleValue()),
                rating,
                progress.masteryLevel(),
                progress.memoryStrength(),
                progress.practiceCount(),
                progress.lapseCount(),
                progress.lastPracticedAt(),
                progress.nextReviewAt(),
                MemoryConversionConfidence.LOW
        );
    }
}
