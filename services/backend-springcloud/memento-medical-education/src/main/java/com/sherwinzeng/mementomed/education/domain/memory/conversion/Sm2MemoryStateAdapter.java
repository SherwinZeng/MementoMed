package com.sherwinzeng.mementomed.education.domain.memory.conversion;

import java.time.Duration;
import java.time.Instant;

import org.springframework.stereotype.Component;

import com.google.gson.JsonObject;
import com.sherwinzeng.mementomed.education.domain.memory.MemoryAlgorithmCode;
import com.sherwinzeng.mementomed.education.domain.study.LearnerStudyProgress;

/**
 * Canonical state adapter for SM-2.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Component
public class Sm2MemoryStateAdapter implements MemoryStateAdapter {
    private static final double MIN_EASE_FACTOR = 1.3;
    private static final double DEFAULT_EASE_FACTOR = 2.5;

    @Override
    public MemoryAlgorithmCode algorithmCode() {
        return MemoryAlgorithmCode.SM2;
    }

    @Override
    public CanonicalMemorySnapshot exportState(LearnerStudyProgress progress, Instant convertedAt) {
        JsonObject state = ConversionJsonSupport.tryReadObject(progress.algorithmStateJson());
        if (state == null || !state.has("easeFactor") || !state.has("intervalDays")) {
            return ConversionValueSupport.fallbackSnapshot(algorithmCode(), progress);
        }
        double easeFactor = ConversionJsonSupport.readDouble(state, "easeFactor", DEFAULT_EASE_FACTOR);
        int intervalDays = ConversionJsonSupport.readInt(state, "intervalDays", -1);
        if (easeFactor < MIN_EASE_FACTOR || intervalDays < 0) {
            return ConversionValueSupport.fallbackSnapshot(algorithmCode(), progress);
        }
        int quality = ConversionJsonSupport.readInt(state, "lastQuality", 4);
        return new CanonicalMemorySnapshot(
                algorithmCode(),
                "sm2-v1",
                intervalDays == 0
                        ? ConversionValueSupport.deriveScheduledInterval(progress)
                        : Duration.ofDays(intervalDays),
                ConversionValueSupport.clamp(
                        (DEFAULT_EASE_FACTOR - easeFactor) / (DEFAULT_EASE_FACTOR - MIN_EASE_FACTOR),
                        0.0,
                        1.0
                ),
                ConversionValueSupport.clamp(0.45 + progress.memoryStrength().doubleValue() * 0.5, 0.0, 0.95),
                mapQualityToRating(quality),
                progress.masteryLevel(),
                progress.memoryStrength(),
                progress.practiceCount(),
                progress.lapseCount(),
                progress.lastPracticedAt(),
                progress.nextReviewAt(),
                MemoryConversionConfidence.MEDIUM
        );
    }

    @Override
    public ImportedMemoryState importState(CanonicalMemorySnapshot snapshot) {
        Duration interval = snapshot.scheduledInterval();
        int intervalDays = interval.compareTo(Duration.ofDays(1)) < 0
                ? 0
                : Math.max(1, (int) Math.floor(interval.toSeconds() / 86400.0));
        double easeFactor = ConversionValueSupport.clamp(
                DEFAULT_EASE_FACTOR - snapshot.normalizedDifficulty() * (DEFAULT_EASE_FACTOR - MIN_EASE_FACTOR),
                MIN_EASE_FACTOR,
                DEFAULT_EASE_FACTOR
        );
        int repetition = estimateRepetition(intervalDays, easeFactor, snapshot.practiceCount());

        JsonObject state = new JsonObject();
        state.addProperty("algorithm", algorithmCode().code());
        state.addProperty("easeFactor", ConversionValueSupport.round(easeFactor));
        state.addProperty("repetition", repetition);
        state.addProperty("intervalDays", intervalDays);
        state.addProperty("lastQuality", mapRatingToQuality(snapshot.lastRating()));
        return new ImportedMemoryState(
                interval,
                ConversionValueSupport.discounted(snapshot.masteryLevel(), snapshot.confidence()),
                ConversionValueSupport.discounted(snapshot.memoryStrength(), snapshot.confidence()),
                ConversionJsonSupport.write(state)
        );
    }

    private int estimateRepetition(int intervalDays, double easeFactor, int practiceCount) {
        if (intervalDays == 0 || practiceCount == 0) {
            return 0;
        }
        if (intervalDays <= 1) {
            return 1;
        }
        if (intervalDays <= 6) {
            return Math.min(2, practiceCount);
        }
        double additional = Math.log(intervalDays / 6.0) / Math.log(Math.max(1.31, easeFactor));
        return Math.min(practiceCount, 2 + Math.max(0, (int) Math.floor(additional)));
    }

    private int mapQualityToRating(int quality) {
        if (quality <= 2) {
            return 1;
        }
        return Math.min(4, quality - 1);
    }

    private int mapRatingToQuality(int rating) {
        return Math.min(5, rating + 1);
    }
}
