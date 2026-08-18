package com.sherwinzeng.mementomed.education.domain.memory.conversion;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;

import org.springframework.stereotype.Component;

import com.sherwinzeng.mementomed.education.domain.memory.MemoryAlgorithmCode;
import com.sherwinzeng.mementomed.education.domain.study.LearnerStudyProgress;

/**
 * Enforces the rule that an approximate conversion may add reviews but may never skip one.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Component
public class ConservativeMemoryConversionPolicy {
    public MemoryConversionResult apply(
            LearnerStudyProgress source,
            MemoryAlgorithmCode targetAlgorithm,
            CanonicalMemorySnapshot snapshot,
            ImportedMemoryState importedState,
            Instant convertedAt
    ) {
        Duration maximumInterval = snapshot.scheduledInterval();
        Duration targetInterval = minimum(importedState.initialInterval(), maximumInterval);
        Instant targetReviewAt = calculateReviewAt(source, convertedAt, targetInterval);
        if (targetReviewAt.isAfter(source.nextReviewAt())) {
            targetReviewAt = source.nextReviewAt();
        }

        BigDecimal masteryLevel = minimum(importedState.masteryLevel(), source.masteryLevel());
        BigDecimal memoryStrength = minimum(importedState.memoryStrength(), source.memoryStrength());
        int guardedReviews = source.practiceCount() == 0 ? 0 : snapshot.confidence().guardedReviewCount();
        MemoryMigrationGuard migrationGuard = new MemoryMigrationGuard(guardedReviews, maximumInterval);
        String guardedStateJson = ConversionJsonSupport.addMigrationGuard(
                importedState.algorithmStateJson(),
                snapshot,
                migrationGuard
        );

        return new MemoryConversionResult(
                snapshot.sourceAlgorithm(),
                targetAlgorithm,
                source.status(),
                targetReviewAt,
                source.lastPracticedAt(),
                source.practiceCount(),
                source.lapseCount(),
                masteryLevel,
                memoryStrength,
                guardedStateJson,
                snapshot.confidence(),
                migrationGuard
        );
    }

    private Instant calculateReviewAt(LearnerStudyProgress source, Instant convertedAt, Duration interval) {
        Instant anchor = source.lastPracticedAt() == null ? convertedAt : source.lastPracticedAt();
        return anchor.plus(interval);
    }

    private Duration minimum(Duration first, Duration second) {
        return first.compareTo(second) <= 0 ? first : second;
    }

    private BigDecimal minimum(BigDecimal first, BigDecimal second) {
        return first.compareTo(second) <= 0 ? first : second;
    }
}
