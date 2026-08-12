package com.sherwinzeng.mementomed.education.domain.memory;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;

import org.springframework.stereotype.Component;

import com.google.gson.JsonObject;
import com.sherwinzeng.mementomed.education.domain.study.LearnerStudyProgress;
import com.sherwinzeng.mementomed.education.domain.study.PracticeFeedback;
import com.sherwinzeng.mementomed.education.domain.study.PracticePerformance;

/**
 * FSRS-6 memory scheduling policy for medical study items.
 *
 * <p>FSRS models memory with difficulty, stability, and retrievability. This implementation keeps
 * those values in algorithm state JSON and returns the common review schedule consumed by
 * {@link LearnerStudyProgress}. It intentionally disables interval fuzzing so tests and medical
 * education workflows stay deterministic.</p>
 *
 * @author sherwinzeng <zengxiangruiit@gmail.com>
 */
@Component
public class FsrsMemorySchedulingPolicy implements MemorySchedulingPolicy {
    private static final String STATE_ALGORITHM = "algorithm";
    private static final String STATE_VERSION = "version";
    private static final String STATE_STABILITY = "stability";
    private static final String STATE_DIFFICULTY = "difficulty";
    private static final String STATE_RETRIEVABILITY = "retrievability";
    private static final String STATE_INTERVAL_DAYS = "intervalDays";
    private static final String STATE_LAST_RATING = "lastRating";
    private static final String STATE_DESIRED_RETENTION = "desiredRetention";

    private static final String FSRS_VERSION = "fsrs-6";
    private static final double[] PARAMETERS = {
            0.212, 1.2931, 2.3065, 8.2956, 6.4133, 0.8334, 3.0194,
            0.001, 1.8722, 0.1666, 0.796, 1.4835, 0.0614, 0.2629,
            1.6483, 0.6014, 1.8729, 0.5425, 0.0912, 0.0658, 0.1542
    };
    private static final double DESIRED_RETENTION = 0.9;
    private static final double MIN_DIFFICULTY = 1.0;
    private static final double MAX_DIFFICULTY = 10.0;
    private static final double STABILITY_MIN = 0.001;
    private static final double DECAY = -PARAMETERS[20];
    private static final double FACTOR = Math.pow(0.9, 1 / DECAY) - 1;
    private static final int MAX_INTERVAL_DAYS = 36500;
    private static final Duration RELEARNING_INTERVAL = Duration.ofMinutes(10);

    @Override
    public MemoryAlgorithmCode algorithmCode() {
        return MemoryAlgorithmCode.FSRS;
    }

    @Override
    public ReviewSchedule schedule(LearnerStudyProgress progress, PracticePerformance performance) {
        validateScheduleRequest(progress, performance);

        int rating = mapToFsrsRating(performance);
        FsrsMemoryState currentState = readCurrentState(progress, performance, rating);
        FsrsMemoryState nextState = calculateNextState(progress, performance, currentState, rating);
        Duration interval = calculateInterval(nextState.stability(), rating);
        Instant nextReviewAt = performance.practicedAt().plus(interval);

        BigDecimal masteryLevel = calculateMasteryLevel(nextState, rating);
        BigDecimal memoryStrength = MemoryScheduleSupport.toRatio(nextState.stability() / 30.0);
        String algorithmStateJson = buildStateJson(nextState, interval, rating);

        return new ReviewSchedule(nextReviewAt, masteryLevel, memoryStrength, algorithmStateJson);
    }

    private FsrsMemoryState readCurrentState(
            LearnerStudyProgress progress,
            PracticePerformance performance,
            int rating
    ) {
        if (progress.practiceCount() == 0) {
            return new FsrsMemoryState(initialStability(rating), initialDifficulty(rating), 0.0);
        }
        JsonObject state = MemoryScheduleSupport.readStateObject(progress.algorithmStateJson());
        double stability = MemoryScheduleSupport.readDouble(state, STATE_STABILITY, initialStability(rating));
        double difficulty = MemoryScheduleSupport.readDouble(state, STATE_DIFFICULTY, initialDifficulty(rating));
        double retrievability = calculateRetrievability(
                progress.lastPracticedAt(),
                performance.practicedAt(),
                stability
        );
        return new FsrsMemoryState(clampStability(stability), clampDifficulty(difficulty), retrievability);
    }

    private FsrsMemoryState calculateNextState(
            LearnerStudyProgress progress,
            PracticePerformance performance,
            FsrsMemoryState currentState,
            int rating
    ) {
        if (progress.practiceCount() == 0) {
            return currentState;
        }
        double difficulty = nextDifficulty(currentState.difficulty(), rating);
        double stability = nextStability(progress, performance, currentState, difficulty, rating);
        return new FsrsMemoryState(stability, difficulty, currentState.retrievability());
    }

    private double nextStability(
            LearnerStudyProgress progress,
            PracticePerformance performance,
            FsrsMemoryState currentState,
            double difficulty,
            int rating
    ) {
        double elapsedDays = elapsedDays(progress.lastPracticedAt(), performance.practicedAt());
        if (elapsedDays < 1.0) {
            return shortTermStability(currentState.stability(), rating);
        }
        if (rating == 1) {
            return nextForgetStability(difficulty, currentState.stability(), currentState.retrievability());
        }
        return nextRecallStability(difficulty, currentState.stability(), currentState.retrievability(), rating);
    }

    private int mapToFsrsRating(PracticePerformance performance) {
        if (performance.recallFailed()) {
            return 1;
        }
        return switch (performance.feedback()) {
            case AGAIN -> 1;
            case HARD -> 2;
            case GOOD -> 3;
            case EASY -> 4;
        };
    }

    private double initialStability(int rating) {
        return clampStability(PARAMETERS[rating - 1]);
    }

    private double initialDifficulty(int rating) {
        return initialDifficulty(rating, true);
    }

    private double initialDifficulty(int rating, boolean clamp) {
        double difficulty = PARAMETERS[4] - Math.exp(PARAMETERS[5] * (rating - 1)) + 1;
        return clamp ? clampDifficulty(difficulty) : difficulty;
    }

    private double calculateRetrievability(Instant lastPracticedAt, Instant practicedAt, double stability) {
        if (lastPracticedAt == null) {
            return 0.0;
        }
        double elapsedDays = elapsedDays(lastPracticedAt, practicedAt);
        return forgettingCurve(elapsedDays, stability);
    }

    private double forgettingCurve(double elapsedDays, double stability) {
        if (elapsedDays <= 0) {
            return 1.0;
        }
        return Math.pow(1 + FACTOR * elapsedDays / stability, DECAY);
    }

    private double nextDifficulty(double difficulty, int rating) {
        double initialEasyDifficulty = initialDifficulty(4, false);
        double deltaDifficulty = -(PARAMETERS[6] * (rating - 3));
        double dampedDifficulty = difficulty + (10.0 - difficulty) * deltaDifficulty / 9.0;
        return clampDifficulty(PARAMETERS[7] * initialEasyDifficulty + (1 - PARAMETERS[7]) * dampedDifficulty);
    }

    private double shortTermStability(double stability, int rating) {
        double stabilityIncrease = Math.exp(PARAMETERS[17] * (rating - 3 + PARAMETERS[18]))
                * Math.pow(stability, -PARAMETERS[19]);
        if (rating >= 3) {
            stabilityIncrease = Math.max(stabilityIncrease, 1.0);
        }
        return clampStability(stability * stabilityIncrease);
    }

    private double nextRecallStability(double difficulty, double stability, double retrievability, int rating) {
        double hardPenalty = rating == 2 ? PARAMETERS[15] : 1.0;
        double easyBonus = rating == 4 ? PARAMETERS[16] : 1.0;
        double nextStability = stability * (
                1
                        + Math.exp(PARAMETERS[8])
                        * (11 - difficulty)
                        * Math.pow(stability, -PARAMETERS[9])
                        * (Math.exp((1 - retrievability) * PARAMETERS[10]) - 1)
                        * hardPenalty
                        * easyBonus
        );
        return clampStability(nextStability);
    }

    private double nextForgetStability(double difficulty, double stability, double retrievability) {
        double longTermStability = PARAMETERS[11]
                * Math.pow(difficulty, -PARAMETERS[12])
                * (Math.pow(stability + 1, PARAMETERS[13]) - 1)
                * Math.exp((1 - retrievability) * PARAMETERS[14]);
        double shortTermStability = stability / Math.exp(PARAMETERS[17] * PARAMETERS[18]);
        return clampStability(Math.min(longTermStability, shortTermStability));
    }

    private Duration calculateInterval(double stability, int rating) {
        if (rating == 1) {
            return RELEARNING_INTERVAL;
        }
        int intervalDays = nextIntervalDays(stability);
        return Duration.ofDays(intervalDays);
    }

    private int nextIntervalDays(double stability) {
        double interval = (stability / FACTOR) * (Math.pow(DESIRED_RETENTION, 1 / DECAY) - 1);
        int intervalDays = (int) Math.round(interval);
        return Math.max(1, Math.min(intervalDays, MAX_INTERVAL_DAYS));
    }

    private BigDecimal calculateMasteryLevel(FsrsMemoryState state, int rating) {
        double stabilityRatio = Math.min(1.0, state.stability() / 30.0);
        double difficultyRatio = (MAX_DIFFICULTY - state.difficulty()) / (MAX_DIFFICULTY - MIN_DIFFICULTY);
        double ratingRatio = (rating - 1.0) / 3.0;
        double mastery = stabilityRatio * 0.45 + difficultyRatio * 0.35 + ratingRatio * 0.20;
        if (rating == 1) {
            mastery = Math.min(mastery, 0.35);
        }
        return MemoryScheduleSupport.toRatio(mastery);
    }

    private String buildStateJson(FsrsMemoryState state, Duration interval, int rating) {
        JsonObject stateJson = new JsonObject();
        stateJson.addProperty(STATE_ALGORITHM, algorithmCode().code());
        stateJson.addProperty(STATE_VERSION, FSRS_VERSION);
        stateJson.addProperty(STATE_STABILITY, MemoryScheduleSupport.round(state.stability()));
        stateJson.addProperty(STATE_DIFFICULTY, MemoryScheduleSupport.round(state.difficulty()));
        stateJson.addProperty(STATE_RETRIEVABILITY, MemoryScheduleSupport.round(state.retrievability()));
        stateJson.addProperty(STATE_INTERVAL_DAYS, interval.toDays());
        stateJson.addProperty(STATE_LAST_RATING, rating);
        stateJson.addProperty(STATE_DESIRED_RETENTION, DESIRED_RETENTION);
        return MemoryScheduleSupport.writeStateObject(stateJson);
    }

    private double elapsedDays(Instant lastPracticedAt, Instant practicedAt) {
        if (lastPracticedAt == null) {
            return 0.0;
        }
        return Math.max(0.0, Duration.between(lastPracticedAt, practicedAt).toSeconds() / 86400.0);
    }

    private double clampDifficulty(double difficulty) {
        return Math.max(MIN_DIFFICULTY, Math.min(MAX_DIFFICULTY, difficulty));
    }

    private double clampStability(double stability) {
        return Math.max(STABILITY_MIN, stability);
    }

    private record FsrsMemoryState(double stability, double difficulty, double retrievability) {
    }
}
