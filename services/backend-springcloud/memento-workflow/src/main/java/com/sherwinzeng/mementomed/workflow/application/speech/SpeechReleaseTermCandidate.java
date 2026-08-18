package com.sherwinzeng.mementomed.workflow.application.speech;

import java.util.Objects;

/**
 * One management-provided medical term candidate before global workflow deduplication.
 *
 * @param termId expected canonical term id when already known
 * @param englishTerm English term used for canonical lookup
 * @param speechText optional explicit TTS correction
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record SpeechReleaseTermCandidate(Long termId, String englishTerm, String speechText) {
    public SpeechReleaseTermCandidate {
        if (termId != null && termId <= 0) {
            throw new IllegalArgumentException("termId must be positive when provided");
        }
        Objects.requireNonNull(englishTerm, "englishTerm must not be null");
        englishTerm = englishTerm.strip();
        if (englishTerm.isBlank()) {
            throw new IllegalArgumentException("englishTerm must not be blank");
        }
        speechText = speechText == null || speechText.isBlank() ? null : speechText.strip();
        if (speechText != null && speechText.length() > 1024) {
            throw new IllegalArgumentException("speechText must not exceed 1024 characters");
        }
    }
}
