package com.sherwinzeng.mementomed.education.domain.memory;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;

/**
 * Package-private support methods shared by memory scheduling policies.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
final class MemoryScheduleSupport {
    private static final BigDecimal MIN_RATIO = BigDecimal.ZERO;
    private static final BigDecimal MAX_RATIO = BigDecimal.ONE;
    private static final Gson GSON = new Gson();

    private MemoryScheduleSupport() {
    }

    static BigDecimal requireRatio(BigDecimal value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        if (value.compareTo(MIN_RATIO) < 0 || value.compareTo(MAX_RATIO) > 0) {
            throw new IllegalArgumentException(fieldName + " must be between 0 and 1");
        }
        return value.stripTrailingZeros();
    }

    static BigDecimal adjustRatio(BigDecimal currentValue, double delta) {
        Objects.requireNonNull(currentValue, "currentValue must not be null");
        return toRatio(currentValue.doubleValue() + delta);
    }

    static BigDecimal toRatio(double value) {
        double clampedValue = Math.max(MIN_RATIO.doubleValue(), Math.min(MAX_RATIO.doubleValue(), value));
        return BigDecimal.valueOf(clampedValue).setScale(4, RoundingMode.HALF_UP).stripTrailingZeros();
    }

    static double round(double value) {
        return BigDecimal.valueOf(value).setScale(4, RoundingMode.HALF_UP).doubleValue();
    }

    static String normalizeStateJson(String algorithmStateJson) {
        if (algorithmStateJson == null || algorithmStateJson.isBlank()) {
            return "{}";
        }
        return algorithmStateJson;
    }

    static JsonObject readStateObject(String algorithmStateJson) {
        String normalizedStateJson = normalizeStateJson(algorithmStateJson);
        try {
            if ("{}".equals(normalizedStateJson)) {
                return new JsonObject();
            }
            return JsonParser.parseString(normalizedStateJson).getAsJsonObject();
        } catch (IllegalStateException | JsonSyntaxException ex) {
            throw new IllegalArgumentException("algorithmStateJson must be a valid JSON object", ex);
        }
    }

    static String writeStateObject(JsonObject state) {
        Objects.requireNonNull(state, "state must not be null");
        return GSON.toJson(state);
    }

    static int readInt(JsonObject state, String memberName, int defaultValue) {
        if (!state.has(memberName) || state.get(memberName).isJsonNull()) {
            return defaultValue;
        }
        return state.get(memberName).getAsInt();
    }

    static double readDouble(JsonObject state, String memberName, double defaultValue) {
        if (!state.has(memberName) || state.get(memberName).isJsonNull()) {
            return defaultValue;
        }
        return state.get(memberName).getAsDouble();
    }
}
