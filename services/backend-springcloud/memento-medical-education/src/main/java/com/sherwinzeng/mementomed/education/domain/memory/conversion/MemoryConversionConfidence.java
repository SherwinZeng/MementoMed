package com.sherwinzeng.mementomed.education.domain.memory.conversion;

/**
 * Confidence level of a memory-state conversion.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public enum MemoryConversionConfidence {
    HIGH(1),
    MEDIUM(2),
    LOW(3);

    private final int guardedReviewCount;

    MemoryConversionConfidence(int guardedReviewCount) {
        this.guardedReviewCount = guardedReviewCount;
    }

    public int guardedReviewCount() {
        return guardedReviewCount;
    }
}
