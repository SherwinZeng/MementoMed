package com.sherwinzeng.mementomed.education.domain.memory.conversion;

import java.time.Duration;
import java.time.Instant;

import org.springframework.stereotype.Component;

import com.google.gson.JsonObject;
import com.sherwinzeng.mementomed.education.domain.memory.MemoryAlgorithmCode;
import com.sherwinzeng.mementomed.education.domain.study.LearnerStudyProgress;

/**
 * Canonical state adapter for FSRS-6.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Component
public class FsrsMemoryStateAdapter implements MemoryStateAdapter {
    private static final double MIN_STABILITY = 0.001;

    @Override
    public MemoryAlgorithmCode algorithmCode() {
        return MemoryAlgorithmCode.FSRS;
    }

    @Override
    public CanonicalMemorySnapshot exportState(LearnerStudyProgress progress, Instant convertedAt) {
        JsonObject state = ConversionJsonSupport.tryReadObject(progress.algorithmStateJson());
        if (state == null || !state.has("stability") || !state.has("difficulty")) {
            return ConversionValueSupport.fallbackSnapshot(algorithmCode(), progress);
        }
        double stability = ConversionJsonSupport.readDouble(state, "stability", 0.0);
        double difficulty = ConversionJsonSupport.readDouble(state, "difficulty", 10.0);
        if (stability <= 0.0 || difficulty < 1.0 || difficulty > 10.0) {
            return ConversionValueSupport.fallbackSnapshot(algorithmCode(), progress);
        }
        long intervalDays = Math.max(0, ConversionJsonSupport.readInt(state, "intervalDays", 0));
        Duration interval = intervalDays == 0
                ? ConversionValueSupport.deriveScheduledInterval(progress)
                : Duration.ofDays(intervalDays);
        return new CanonicalMemorySnapshot(
                algorithmCode(),
                ConversionJsonSupport.readString(state, "version", "fsrs-6"),
                interval,
                ConversionValueSupport.clamp((difficulty - 1.0) / 9.0, 0.0, 1.0),
                ConversionValueSupport.clamp(
                        ConversionJsonSupport.readDouble(state, "retrievability", progress.memoryStrength().doubleValue()),
                        0.0,
                        1.0
                ),
                clampRating(ConversionJsonSupport.readInt(state, "lastRating", 3)),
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
        double intervalDays = interval.toSeconds() / 86400.0;
        double strengthStability = Math.max(MIN_STABILITY, snapshot.memoryStrength().doubleValue() * 30.0);
        double stability = Math.max(MIN_STABILITY, Math.min(Math.max(MIN_STABILITY, intervalDays), strengthStability));
        int persistedIntervalDays = interval.compareTo(Duration.ofDays(1)) < 0
                ? 0
                : Math.max(1, (int) Math.floor(intervalDays));

        JsonObject state = new JsonObject();
        state.addProperty("algorithm", algorithmCode().code());
        state.addProperty("version", "fsrs-6");
        state.addProperty("stability", ConversionValueSupport.round(stability));
        state.addProperty(
                "difficulty",
                ConversionValueSupport.round(1.0 + snapshot.normalizedDifficulty() * 9.0)
        );
        state.addProperty("retrievability", ConversionValueSupport.round(snapshot.estimatedRetention()));
        state.addProperty("intervalDays", persistedIntervalDays);
        state.addProperty("lastRating", snapshot.lastRating());
        state.addProperty("desiredRetention", 0.9);
        return new ImportedMemoryState(
                interval,
                ConversionValueSupport.discounted(snapshot.masteryLevel(), snapshot.confidence()),
                ConversionValueSupport.discounted(snapshot.memoryStrength(), snapshot.confidence()),
                ConversionJsonSupport.write(state)
        );
    }

    private int clampRating(int rating) {
        return Math.max(1, Math.min(4, rating));
    }
}
