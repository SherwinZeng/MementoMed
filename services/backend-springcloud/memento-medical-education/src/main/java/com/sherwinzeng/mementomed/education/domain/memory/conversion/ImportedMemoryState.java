package com.sherwinzeng.mementomed.education.domain.memory.conversion;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Objects;

/**
 * Target-algorithm state proposed by an adapter before conservative constraints are applied.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param initialInterval first interval represented by the target private state
 * @param masteryLevel target common mastery ratio
 * @param memoryStrength target common memory-strength ratio
 * @param algorithmStateJson target algorithm private state
 */
public record ImportedMemoryState(
        Duration initialInterval,
        BigDecimal masteryLevel,
        BigDecimal memoryStrength,
        String algorithmStateJson
) {
    public ImportedMemoryState {
        initialInterval = Objects.requireNonNull(initialInterval, "initialInterval must not be null");
        if (initialInterval.isNegative()) {
            throw new IllegalArgumentException("initialInterval must not be negative");
        }
        masteryLevel = ConversionValueSupport.requireRatio(masteryLevel, "masteryLevel");
        memoryStrength = ConversionValueSupport.requireRatio(memoryStrength, "memoryStrength");
        algorithmStateJson = ConversionJsonSupport.normalize(algorithmStateJson);
    }
}
