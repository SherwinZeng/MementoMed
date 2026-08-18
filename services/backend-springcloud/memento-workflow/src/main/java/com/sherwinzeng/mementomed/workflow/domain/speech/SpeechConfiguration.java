package com.sherwinzeng.mementomed.workflow.domain.speech;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Immutable TTS provider configuration captured by a speech release.
 *
 * @param provider TTS provider code
 * @param model provider model code
 * @param voice provider voice code
 * @param format output audio format
 * @param sampleRate output sample rate
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record SpeechConfiguration(
        String provider,
        String model,
        String voice,
        String format,
        int sampleRate
) {
    private static final Pattern CODE_PATTERN = Pattern.compile("[a-zA-Z0-9._-]{1,128}");

    public SpeechConfiguration {
        provider = normalizeCode(provider, "provider");
        model = normalizeCode(model, "model");
        voice = normalizeCode(voice, "voice");
        format = normalizeCode(format, "format").toLowerCase(Locale.ROOT);
        if (sampleRate <= 0) {
            throw new IllegalArgumentException("sampleRate must be positive");
        }
    }

    private static String normalizeCode(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        String normalized = value.strip();
        if (!CODE_PATTERN.matcher(normalized).matches()) {
            throw new IllegalArgumentException(fieldName + " contains unsupported characters");
        }
        return normalized;
    }
}
