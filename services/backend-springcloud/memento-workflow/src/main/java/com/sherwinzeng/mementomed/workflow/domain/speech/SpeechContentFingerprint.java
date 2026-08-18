package com.sherwinzeng.mementomed.workflow.domain.speech;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Objects;

/**
 * Computes the cross-language content hash that decides whether TTS must run again.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public final class SpeechContentFingerprint {
    private static final String FIELD_SEPARATOR = "\u001f";

    private SpeechContentFingerprint() {
    }

    public static String sha256(String speechText, SpeechConfiguration configuration) {
        Objects.requireNonNull(configuration, "configuration must not be null");
        Objects.requireNonNull(speechText, "speechText must not be null");
        String normalizedSpeechText = speechText.strip();
        if (normalizedSpeechText.isBlank()) {
            throw new IllegalArgumentException("speechText must not be blank");
        }
        String canonical = String.join(
                FIELD_SEPARATOR,
                normalizedSpeechText,
                configuration.provider(),
                configuration.model(),
                configuration.voice(),
                configuration.format(),
                Integer.toString(configuration.sampleRate())
        );
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(canonical.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }
}
