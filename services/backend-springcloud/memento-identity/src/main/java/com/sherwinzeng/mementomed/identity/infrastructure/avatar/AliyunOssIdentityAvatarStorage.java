package com.sherwinzeng.mementomed.identity.infrastructure.avatar;

import java.io.ByteArrayInputStream;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.ObjectMetadata;
import com.sherwinzeng.mementomed.identity.application.account.IdentityAvatarBinary;
import com.sherwinzeng.mementomed.identity.application.account.IdentityAvatarStorage;
import com.sherwinzeng.mementomed.identity.application.account.StoredIdentityAvatar;
import com.sherwinzeng.mementomed.identity.infrastructure.aliyun.AliyunAccessKeyProperties;

import lombok.extern.slf4j.Slf4j;

/**
 * Aliyun OSS adapter for durable identity avatar storage.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Slf4j
@Component
public class AliyunOssIdentityAvatarStorage implements IdentityAvatarStorage {
    private final IdentityAvatarOssProperties properties;
    private final AliyunAccessKeyProperties accessKeyProperties;

    @Autowired
    public AliyunOssIdentityAvatarStorage(
            IdentityAvatarOssProperties properties,
            AliyunAccessKeyProperties accessKeyProperties
    ) {
        this.properties = Objects.requireNonNull(properties, "properties must not be null");
        this.accessKeyProperties = Objects.requireNonNull(accessKeyProperties, "accessKeyProperties must not be null");
    }

    /**
     * Checks that all credentials and object location settings are available.
     *
     * @return {@code true} when OSS avatar storage can be used
     */
    @Override
    public boolean isAvailable() {
        return properties.isEnabled()
                && StringUtils.hasText(properties.getEndpoint())
                && StringUtils.hasText(properties.getBucket())
                && StringUtils.hasText(accessKeyProperties.getAccessKeyId())
                && StringUtils.hasText(accessKeyProperties.getAccessKeySecret());
    }

    /**
     * Allocates an immutable object key scoped to the owning identity user.
     *
     * @param publicUserId public user identifier used as the ownership namespace
     * @param avatarAssetId stable avatar asset identifier
     * @param extension verified image extension
     * @return normalized OSS object key
     */
    @Override
    public String allocateObjectKey(String publicUserId, String avatarAssetId, String extension) {
        Objects.requireNonNull(publicUserId, "publicUserId must not be null");
        Objects.requireNonNull(avatarAssetId, "avatarAssetId must not be null");
        Objects.requireNonNull(extension, "extension must not be null");
        String normalizedOwner = publicUserId.trim().replaceAll("[^A-Za-z0-9_-]", "_");
        String normalizedAssetId = avatarAssetId.trim().replaceAll("[^A-Za-z0-9_-]", "_");
        String normalizedExtension = extension.trim().toLowerCase().replaceAll("[^a-z0-9]", "");
        if (normalizedOwner.isBlank() || normalizedAssetId.isBlank() || normalizedExtension.isBlank()) {
            throw new IllegalArgumentException("Avatar object key components must not be blank");
        }
        return normalizePrefix(properties.getObjectPrefix())
                + normalizedOwner
                + "/"
                + normalizedAssetId
                + "."
                + normalizedExtension;
    }

    /**
     * Uploads one validated avatar and returns its immutable public URL.
     *
     * @param objectKey preallocated identity-owned object key
     * @param avatar validated avatar binary
     * @return durable OSS object location
     */
    @Override
    public StoredIdentityAvatar store(String objectKey, IdentityAvatarBinary avatar) {
        Objects.requireNonNull(objectKey, "objectKey must not be null");
        Objects.requireNonNull(avatar, "avatar must not be null");
        if (!isAvailable()) {
            throw new IllegalStateException("Aliyun OSS avatar storage is not configured");
        }
        validateManagedObjectKey(objectKey);

        byte[] content = avatar.content();
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentType(avatar.contentType());
        metadata.setContentLength(content.length);
        metadata.setCacheControl("public, max-age=31536000, immutable");

        OSS ossClient = new OSSClientBuilder().build(
                properties.getEndpoint().trim(),
                accessKeyProperties.getAccessKeyId().trim(),
                accessKeyProperties.getAccessKeySecret().trim()
        );
        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(content)) {
            ossClient.putObject(properties.getBucket().trim(), objectKey, inputStream, metadata);
            log.info("Identity avatar uploaded to OSS, objectKey={}", objectKey);
            return new StoredIdentityAvatar(objectKey, buildPublicUrl(objectKey));
        } catch (Exception exception) {
            log.error("Identity avatar upload to OSS failed, objectKey={}", objectKey, exception);
            throw new IllegalStateException("Aliyun OSS avatar upload failed", exception);
        } finally {
            ossClient.shutdown();
        }
    }

    /**
     * Deletes one identity-owned OSS object idempotently.
     *
     * @param objectKey identity-owned object key
     */
    @Override
    public void delete(String objectKey) {
        Objects.requireNonNull(objectKey, "objectKey must not be null");
        if (!isAvailable()) {
            throw new IllegalStateException("Aliyun OSS avatar storage is not configured");
        }
        validateManagedObjectKey(objectKey);
        OSS ossClient = new OSSClientBuilder().build(
                properties.getEndpoint().trim(),
                accessKeyProperties.getAccessKeyId().trim(),
                accessKeyProperties.getAccessKeySecret().trim()
        );
        try {
            ossClient.deleteObject(properties.getBucket().trim(), objectKey);
            log.info("Identity avatar deleted from OSS, objectKey={}", objectKey);
        } catch (Exception exception) {
            log.error("Identity avatar deletion from OSS failed, objectKey={}", objectKey, exception);
            throw new IllegalStateException("Aliyun OSS avatar deletion failed", exception);
        } finally {
            ossClient.shutdown();
        }
    }

    private void validateManagedObjectKey(String objectKey) {
        String normalizedObjectKey = objectKey.trim();
        String managedPrefix = normalizePrefix(properties.getObjectPrefix());
        if (!normalizedObjectKey.startsWith(managedPrefix)
                || normalizedObjectKey.contains("..")
                || normalizedObjectKey.startsWith("/")) {
            throw new IllegalArgumentException("Avatar object key is outside the managed identity prefix");
        }
    }

    private String buildPublicUrl(String objectKey) {
        String baseUrl;
        if (StringUtils.hasText(properties.getPublicBaseUrl())) {
            baseUrl = properties.getPublicBaseUrl().trim();
        } else {
            String endpoint = properties.getEndpoint().trim().replaceFirst("^https?://", "");
            baseUrl = "https://" + properties.getBucket().trim() + "." + endpoint;
        }
        return baseUrl.replaceAll("/+$", "") + "/" + objectKey;
    }

    private String normalizePrefix(String prefix) {
        if (!StringUtils.hasText(prefix)) {
            return "identity/avatars/";
        }
        String normalized = prefix.trim().replaceAll("^/+", "").replaceAll("/+$", "");
        return normalized + "/";
    }
}
