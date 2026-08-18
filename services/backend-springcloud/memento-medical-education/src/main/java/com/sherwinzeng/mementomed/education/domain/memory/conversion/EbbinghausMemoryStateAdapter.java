package com.sherwinzeng.mementomed.education.domain.memory.conversion;

import java.time.Duration;
import java.time.Instant;
import java.util.Locale;

import org.springframework.stereotype.Component;

import com.google.gson.JsonObject;
import com.sherwinzeng.mementomed.education.domain.memory.MemoryAlgorithmCode;
import com.sherwinzeng.mementomed.education.domain.study.LearnerStudyProgress;

/**
 * Canonical state adapter for the staged Ebbinghaus policy.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Component
public class EbbinghausMemoryStateAdapter implements MemoryStateAdapter {
    private static final Duration[] REVIEW_INTERVALS = {
            Duration.ofMinutes(20),
            Duration.ofHours(1),
            Duration.ofHours(8),
            Duration.ofDays(1),
            Duration.ofDays(2),
            Duration.ofDays(4),
            Duration.ofDays(7),
            Duration.ofDays(15),
            Duration.ofDays(30)
    };

    @Override
    public MemoryAlgorithmCode algorithmCode() {
        return MemoryAlgorithmCode.EBBINGHAUS;
    }

    @Override
    public CanonicalMemorySnapshot exportState(LearnerStudyProgress progress, Instant convertedAt) {
        JsonObject state = ConversionJsonSupport.tryReadObject(progress.algorithmStateJson());
        if (state == null || !state.has("stage")) {
            return ConversionValueSupport.fallbackSnapshot(algorithmCode(), progress);
        }
        int stage = ConversionJsonSupport.readInt(state, "stage", -1);
        if (stage < 0 || stage >= REVIEW_INTERVALS.length) {
            return ConversionValueSupport.fallbackSnapshot(algorithmCode(), progress);
        }
        Duration interval = ConversionJsonSupport.readDuration(state, "reviewInterval", REVIEW_INTERVALS[stage]);
        if (interval.isNegative() || interval.isZero()) {
            interval = ConversionValueSupport.deriveScheduledInterval(progress);
        }
        return new CanonicalMemorySnapshot(
                algorithmCode(),
                "ebbinghaus-staged-v1",
                interval,
                1.0 - (double) stage / (REVIEW_INTERVALS.length - 1),
                ConversionValueSupport.clamp(0.45 + (double) stage / 16.0, 0.0, 0.95),
                mapFeedbackToRating(ConversionJsonSupport.readString(state, "lastFeedback", "GOOD")),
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
        int stage = floorStage(interval);
        JsonObject state = new JsonObject();
        state.addProperty("algorithm", algorithmCode().code());
        state.addProperty("stage", stage);
        state.addProperty("reviewInterval", interval.toString());
        state.addProperty("lastFeedback", mapRatingToFeedback(snapshot.lastRating()));
        return new ImportedMemoryState(
                interval,
                ConversionValueSupport.discounted(snapshot.masteryLevel(), snapshot.confidence()),
                ConversionValueSupport.discounted(snapshot.memoryStrength(), snapshot.confidence()),
                ConversionJsonSupport.write(state)
        );
    }

    private int floorStage(Duration interval) {
        int stage = 0;
        for (int index = 0; index < REVIEW_INTERVALS.length; index++) {
            if (REVIEW_INTERVALS[index].compareTo(interval) <= 0) {
                stage = index;
            } else {
                break;
            }
        }
        return stage;
    }

    private int mapFeedbackToRating(String feedback) {
        return switch (feedback.toUpperCase(Locale.ROOT)) {
            case "AGAIN" -> 1;
            case "HARD" -> 2;
            case "EASY" -> 4;
            default -> 3;
        };
    }

    private String mapRatingToFeedback(int rating) {
        return switch (rating) {
            case 1 -> "AGAIN";
            case 2 -> "HARD";
            default -> "GOOD";
        };
    }
}
