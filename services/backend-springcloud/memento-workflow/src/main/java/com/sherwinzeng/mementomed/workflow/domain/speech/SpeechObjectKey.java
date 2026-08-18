package com.sherwinzeng.mementomed.workflow.domain.speech;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Deterministic immutable OSS key for one generated canonical-term speech asset.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public final class SpeechObjectKey {
    private static final Pattern RELEASE_PATTERN = Pattern.compile("[a-zA-Z0-9._-]{1,96}");

    private SpeechObjectKey() {
    }

    public static String build(
            String releaseVersion,
            SpeechConfiguration configuration,
            long termId,
            String contentHash
    ) {
        Objects.requireNonNull(releaseVersion, "releaseVersion must not be null");
        Objects.requireNonNull(configuration, "configuration must not be null");
        Objects.requireNonNull(contentHash, "contentHash must not be null");
        if (!RELEASE_PATTERN.matcher(releaseVersion).matches()) {
            throw new IllegalArgumentException("releaseVersion contains unsupported characters");
        }
        if (termId <= 0) {
            throw new IllegalArgumentException("termId must be positive");
        }
        if (!contentHash.matches("[0-9a-f]{64}")) {
            throw new IllegalArgumentException("contentHash must be a lowercase SHA-256 value");
        }
        return "medical-vocabulary/releases/"
                + releaseVersion + "/"
                + configuration.provider() + "/"
                + configuration.model() + "/"
                + configuration.voice() + "/"
                + termId + "-" + contentHash + "." + configuration.format();
    }
}
