package com.sherwinzeng.mementomed.education.domain.memory.conversion;

import java.time.Duration;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;

/**
 * Defensive JSON access for versioned algorithm state conversion.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
final class ConversionJsonSupport {
    static final String GUARD_SOURCE_ALGORITHM = "migrationSourceAlgorithm";
    static final String GUARD_CONFIDENCE = "migrationConfidence";
    static final String GUARD_REVIEWS_REMAINING = "migrationGuardReviewsRemaining";
    static final String GUARD_MAX_INTERVAL = "migrationGuardMaxInterval";

    private static final Gson GSON = new Gson();

    private ConversionJsonSupport() {
    }

    static JsonObject tryReadObject(String json) {
        try {
            return JsonParser.parseString(normalize(json)).getAsJsonObject();
        } catch (IllegalStateException | JsonSyntaxException | UnsupportedOperationException ex) {
            return null;
        }
    }

    static String normalize(String json) {
        return json == null || json.isBlank() ? "{}" : json;
    }

    static String write(JsonObject state) {
        return GSON.toJson(state);
    }

    static int readInt(JsonObject state, String name, int defaultValue) {
        try {
            return state != null && state.has(name) && !state.get(name).isJsonNull()
                    ? state.get(name).getAsInt()
                    : defaultValue;
        } catch (RuntimeException ex) {
            return defaultValue;
        }
    }

    static double readDouble(JsonObject state, String name, double defaultValue) {
        try {
            return state != null && state.has(name) && !state.get(name).isJsonNull()
                    ? state.get(name).getAsDouble()
                    : defaultValue;
        } catch (RuntimeException ex) {
            return defaultValue;
        }
    }

    static String readString(JsonObject state, String name, String defaultValue) {
        try {
            return state != null && state.has(name) && !state.get(name).isJsonNull()
                    ? state.get(name).getAsString()
                    : defaultValue;
        } catch (RuntimeException ex) {
            return defaultValue;
        }
    }

    static String addMigrationGuard(
            String algorithmStateJson,
            CanonicalMemorySnapshot snapshot,
            MemoryMigrationGuard guard
    ) {
        JsonObject state = tryReadObject(algorithmStateJson);
        if (state == null) {
            state = new JsonObject();
        }
        state.addProperty(GUARD_SOURCE_ALGORITHM, snapshot.sourceAlgorithm().code());
        state.addProperty(GUARD_CONFIDENCE, snapshot.confidence().name());
        state.addProperty(GUARD_REVIEWS_REMAINING, guard.reviewsRemaining());
        state.addProperty(GUARD_MAX_INTERVAL, guard.maximumInterval().toString());
        return write(state);
    }

    static String carryMigrationGuard(String algorithmStateJson, JsonObject currentState, int reviewsRemaining) {
        JsonObject state = tryReadObject(algorithmStateJson);
        if (state == null) {
            state = new JsonObject();
        }
        state.addProperty(
                GUARD_SOURCE_ALGORITHM,
                readString(currentState, GUARD_SOURCE_ALGORITHM, "unknown")
        );
        state.addProperty(
                GUARD_CONFIDENCE,
                readString(currentState, GUARD_CONFIDENCE, MemoryConversionConfidence.LOW.name())
        );
        state.addProperty(GUARD_REVIEWS_REMAINING, reviewsRemaining);
        state.addProperty(
                GUARD_MAX_INTERVAL,
                readString(currentState, GUARD_MAX_INTERVAL, Duration.ZERO.toString())
        );
        return write(state);
    }

    static Duration readDuration(JsonObject state, String name, Duration defaultValue) {
        try {
            return Duration.parse(readString(state, name, defaultValue.toString()));
        } catch (RuntimeException ex) {
            return defaultValue;
        }
    }
}
