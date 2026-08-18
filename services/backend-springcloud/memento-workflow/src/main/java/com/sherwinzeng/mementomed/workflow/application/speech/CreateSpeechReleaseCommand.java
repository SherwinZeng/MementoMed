package com.sherwinzeng.mementomed.workflow.application.speech;

import java.util.List;
import java.util.Objects;

import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechConfiguration;

/**
 * Internal command that plans one complete immutable speech release.
 *
 * @param releaseVersion unique immutable publication version
 * @param configuration configured TTS execution profile
 * @param terms department-spanning term candidates to deduplicate
 * @param traceId distributed trace identifier when available
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record CreateSpeechReleaseCommand(
        String releaseVersion,
        SpeechConfiguration configuration,
        List<SpeechReleaseTermCandidate> terms,
        String traceId
) {
    public CreateSpeechReleaseCommand {
        Objects.requireNonNull(releaseVersion, "releaseVersion must not be null");
        releaseVersion = releaseVersion.strip();
        if (releaseVersion.isBlank()) {
            throw new IllegalArgumentException("releaseVersion must not be blank");
        }
        Objects.requireNonNull(configuration, "configuration must not be null");
        terms = List.copyOf(Objects.requireNonNull(terms, "terms must not be null"));
        if (terms.isEmpty()) {
            throw new IllegalArgumentException("terms must not be empty");
        }
        traceId = traceId == null ? "" : traceId.strip();
    }
}
