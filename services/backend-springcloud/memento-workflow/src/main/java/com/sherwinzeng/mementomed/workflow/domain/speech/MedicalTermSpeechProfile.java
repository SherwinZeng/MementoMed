package com.sherwinzeng.mementomed.workflow.domain.speech;

import java.util.Objects;

/**
 * Optional persisted speech-text correction for one canonical medical term.
 *
 * @param termId canonical term identifier
 * @param speechText corrected TTS input
 * @param revision monotonic correction revision
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record MedicalTermSpeechProfile(long termId, String speechText, long revision) {
    public MedicalTermSpeechProfile {
        if (termId <= 0) {
            throw new IllegalArgumentException("termId must be positive");
        }
        Objects.requireNonNull(speechText, "speechText must not be null");
        speechText = speechText.strip();
        if (speechText.isBlank()) {
            throw new IllegalArgumentException("speechText must not be blank");
        }
        if (revision <= 0) {
            throw new IllegalArgumentException("revision must be positive");
        }
    }
}
