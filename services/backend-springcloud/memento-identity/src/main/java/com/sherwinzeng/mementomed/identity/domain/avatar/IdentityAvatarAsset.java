package com.sherwinzeng.mementomed.identity.domain.avatar;

import java.time.Instant;
import java.util.Objects;

/**
 * Identity-owned aggregate representing the complete lifecycle of one avatar object.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record IdentityAvatarAsset(
        Long id,
        String assetId,
        Long userId,
        String objectKey,
        String publicUrl,
        String contentType,
        long contentLength,
        IdentityAvatarAssetStatus status,
        String failureReason,
        int version,
        Instant activatedAt,
        Instant retirementRequestedAt,
        Instant retiredAt,
        Instant createdAt,
        Instant updatedAt
) {
    /**
     * Normalizes and validates a persisted avatar aggregate.
     */
    public IdentityAvatarAsset {
        assetId = requireText(assetId, "assetId");
        Objects.requireNonNull(userId, "userId must not be null");
        objectKey = requireText(objectKey, "objectKey");
        publicUrl = normalizeNullable(publicUrl);
        contentType = requireText(contentType, "contentType");
        if (contentLength <= 0) {
            throw new IllegalArgumentException("contentLength must be positive");
        }
        Objects.requireNonNull(status, "status must not be null");
        failureReason = normalizeNullable(failureReason);
        Objects.requireNonNull(createdAt, "createdAt must not be null");
        Objects.requireNonNull(updatedAt, "updatedAt must not be null");
    }

    /**
     * Creates the first persisted state before any external object storage operation.
     *
     * @param assetId stable avatar asset identifier
     * @param userId owning identity user
     * @param objectKey preallocated OSS object key
     * @param contentType verified image content type
     * @param contentLength verified image size
     * @param now creation time
     * @return pending avatar aggregate
     */
    public static IdentityAvatarAsset pendingUpload(
            String assetId,
            Long userId,
            String objectKey,
            String contentType,
            long contentLength,
            Instant now
    ) {
        return new IdentityAvatarAsset(
                null,
                assetId,
                userId,
                objectKey,
                null,
                contentType,
                contentLength,
                IdentityAvatarAssetStatus.PENDING_UPLOAD,
                null,
                0,
                null,
                null,
                null,
                now,
                now
        );
    }

    /**
     * Activates a successfully stored avatar object.
     *
     * @param newPublicUrl durable public URL
     * @param now activation time
     * @return active avatar aggregate
     */
    public IdentityAvatarAsset activate(String newPublicUrl, Instant now) {
        requireStatus(IdentityAvatarAssetStatus.PENDING_UPLOAD);
        return transition(
                IdentityAvatarAssetStatus.ACTIVE,
                requireText(newPublicUrl, "newPublicUrl"),
                null,
                now,
                null,
                null,
                now
        );
    }

    /**
     * Marks the active object for asynchronous retirement.
     *
     * @param now retirement request time
     * @return retirement-pending avatar aggregate
     */
    public IdentityAvatarAsset requestRetirement(Instant now) {
        requireStatus(IdentityAvatarAssetStatus.ACTIVE);
        return transition(
                IdentityAvatarAssetStatus.RETIREMENT_PENDING,
                publicUrl,
                null,
                activatedAt,
                now,
                null,
                now
        );
    }

    /**
     * Records that the external upload failed before activation.
     *
     * @param reason bounded infrastructure failure description
     * @param now failure time
     * @return upload-failed avatar aggregate
     */
    public IdentityAvatarAsset markUploadFailed(String reason, Instant now) {
        requireStatus(IdentityAvatarAssetStatus.PENDING_UPLOAD);
        return transition(
                IdentityAvatarAssetStatus.UPLOAD_FAILED,
                publicUrl,
                normalizeReason(reason),
                activatedAt,
                retirementRequestedAt,
                retiredAt,
                now
        );
    }

    /**
     * Completes retirement after the object has been removed from OSS.
     *
     * @param now completion time
     * @return retired avatar aggregate
     */
    public IdentityAvatarAsset retire(Instant now) {
        requireAnyStatus(
                IdentityAvatarAssetStatus.RETIREMENT_PENDING,
                IdentityAvatarAssetStatus.UPLOAD_FAILED
        );
        return transition(
                IdentityAvatarAssetStatus.RETIRED,
                publicUrl,
                null,
                activatedAt,
                retirementRequestedAt,
                now,
                now
        );
    }

    /**
     * Marks a terminal retirement failure after all message retries are exhausted.
     *
     * @param reason bounded infrastructure failure description
     * @param now failure time
     * @return retirement-failed avatar aggregate
     */
    public IdentityAvatarAsset markRetirementFailed(String reason, Instant now) {
        requireAnyStatus(
                IdentityAvatarAssetStatus.RETIREMENT_PENDING,
                IdentityAvatarAssetStatus.UPLOAD_FAILED
        );
        return transition(
                IdentityAvatarAssetStatus.RETIREMENT_FAILED,
                publicUrl,
                normalizeReason(reason),
                activatedAt,
                retirementRequestedAt,
                retiredAt,
                now
        );
    }

    private IdentityAvatarAsset transition(
            IdentityAvatarAssetStatus targetStatus,
            String targetPublicUrl,
            String targetFailureReason,
            Instant targetActivatedAt,
            Instant targetRetirementRequestedAt,
            Instant targetRetiredAt,
            Instant targetUpdatedAt
    ) {
        return new IdentityAvatarAsset(
                id,
                assetId,
                userId,
                objectKey,
                targetPublicUrl,
                contentType,
                contentLength,
                targetStatus,
                targetFailureReason,
                version,
                targetActivatedAt,
                targetRetirementRequestedAt,
                targetRetiredAt,
                createdAt,
                targetUpdatedAt
        );
    }

    private void requireStatus(IdentityAvatarAssetStatus expectedStatus) {
        if (status != expectedStatus) {
            throw new IllegalStateException(
                    "Avatar asset " + assetId + " cannot transition from " + status + "; expected " + expectedStatus
            );
        }
    }

    private void requireAnyStatus(
            IdentityAvatarAssetStatus firstExpectedStatus,
            IdentityAvatarAssetStatus secondExpectedStatus
    ) {
        if (status != firstExpectedStatus && status != secondExpectedStatus) {
            throw new IllegalStateException(
                    "Avatar asset " + assetId + " cannot transition from " + status
                            + "; expected " + firstExpectedStatus + " or " + secondExpectedStatus
            );
        }
    }

    private static String normalizeReason(String reason) {
        String normalized = requireText(reason, "reason");
        return normalized.length() <= 500 ? normalized : normalized.substring(0, 500);
    }

    private static String normalizeNullable(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        return normalized.isBlank() ? null : normalized;
    }

    private static String requireText(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        String normalized = value.trim();
        if (normalized.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return normalized;
    }
}
