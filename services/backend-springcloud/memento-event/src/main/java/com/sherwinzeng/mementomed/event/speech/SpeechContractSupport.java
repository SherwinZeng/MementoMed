package com.sherwinzeng.mementomed.event.speech;

import java.util.Objects;

/**
 * Shared validation for immutable speech event payloads.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
final class SpeechContractSupport {
    private SpeechContractSupport() {
    }

    static String requireText(String value, String fieldName) {
        return requireText(value, fieldName, Integer.MAX_VALUE);
    }

    static String requireText(String value, String fieldName, int maximumLength) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        String normalized = value.strip();
        if (normalized.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        if (normalized.length() > maximumLength) {
            throw new IllegalArgumentException(fieldName + " exceeds maximum length " + maximumLength);
        }
        return normalized;
    }

    static long requirePositive(long value, String fieldName) {
        if (value <= 0) {
            throw new IllegalArgumentException(fieldName + " must be positive");
        }
        return value;
    }

    static String optionalText(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }

    static String optionalText(String value, String fieldName, int maximumLength) {
        String normalized = optionalText(value);
        if (normalized != null && normalized.length() > maximumLength) {
            throw new IllegalArgumentException(fieldName + " exceeds maximum length " + maximumLength);
        }
        return normalized;
    }

    static String requireSha256(String value, String fieldName) {
        String normalized = requireText(value, fieldName, 64);
        if (!normalized.matches("[0-9a-f]{64}")) {
            throw new IllegalArgumentException(fieldName + " must be a lowercase SHA-256 value");
        }
        return normalized;
    }
}
