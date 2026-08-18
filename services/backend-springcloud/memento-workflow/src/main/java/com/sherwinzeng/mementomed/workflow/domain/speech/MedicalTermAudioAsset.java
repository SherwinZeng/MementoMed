package com.sherwinzeng.mementomed.workflow.domain.speech;

import java.time.Instant;
import java.util.Objects;

/**
 * Immutable ready audio asset associated with one canonical term in a release.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record MedicalTermAudioAsset(
        String assetId,
        String releaseId,
        String taskId,
        long termId,
        String contentHash,
        String objectKey,
        String etag,
        String checksum,
        long contentLength,
        long durationMs,
        String provider,
        String model,
        String voice,
        String format,
        int sampleRate,
        Instant createdAt
) {
    public MedicalTermAudioAsset {
        assetId = requireText(assetId, "assetId");
        releaseId = requireText(releaseId, "releaseId");
        taskId = requireText(taskId, "taskId");
        if (termId <= 0) {
            throw new IllegalArgumentException("termId must be positive");
        }
        contentHash = requireText(contentHash, "contentHash");
        objectKey = requireText(objectKey, "objectKey");
        etag = optionalText(etag);
        checksum = requireText(checksum, "checksum");
        if (contentLength <= 0 || durationMs <= 0 || sampleRate <= 0) {
            throw new IllegalArgumentException("Audio metadata values must be positive");
        }
        provider = requireText(provider, "provider");
        model = requireText(model, "model");
        voice = requireText(voice, "voice");
        format = requireText(format, "format");
        createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
    }

    public MedicalTermAudioAsset copyForRelease(String newAssetId, String newReleaseId, String newTaskId, Instant now) {
        return new MedicalTermAudioAsset(
                newAssetId, newReleaseId, newTaskId, termId, contentHash, objectKey, etag, checksum,
                contentLength, durationMs, provider, model, voice, format, sampleRate, now);
    }

    private static String requireText(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        String normalized = value.strip();
        if (normalized.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return normalized;
    }

    private static String optionalText(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }
}
