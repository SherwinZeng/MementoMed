package com.sherwinzeng.mementomed.education.domain.memory.conversion;

import java.time.Duration;
import java.util.Objects;

/**
 * Temporary interval guard retained after an approximate algorithm conversion.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param reviewsRemaining number of future reviews that remain guarded
 * @param maximumInterval longest interval allowed while the guard is active
 */
public record MemoryMigrationGuard(int reviewsRemaining, Duration maximumInterval) {
    public MemoryMigrationGuard {
        if (reviewsRemaining < 0) {
            throw new IllegalArgumentException("reviewsRemaining must not be negative");
        }
        maximumInterval = Objects.requireNonNull(maximumInterval, "maximumInterval must not be null");
        if (maximumInterval.isNegative()) {
            throw new IllegalArgumentException("maximumInterval must not be negative");
        }
    }

    public boolean active() {
        return reviewsRemaining > 0;
    }
}
