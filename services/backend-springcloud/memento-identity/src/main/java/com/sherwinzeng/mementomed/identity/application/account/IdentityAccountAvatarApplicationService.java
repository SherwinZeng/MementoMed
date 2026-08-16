package com.sherwinzeng.mementomed.identity.application.account;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sherwinzeng.mementomed.common.application.i18n.MessageLocalizer;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityAccountStatus;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUser;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUserRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * Application service for validating and replacing the current user's avatar.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Slf4j
@Service
public class IdentityAccountAvatarApplicationService {
    static final int MAX_AVATAR_BYTES = 5 * 1024 * 1024;

    private final IdentityUserRepository identityUserRepository;
    private final IdentityAvatarStorage identityAvatarStorage;
    private final IdentityAvatarLifecycleApplicationService avatarLifecycleApplicationService;
    private final MessageLocalizer messageLocalizer;

    @Autowired
    public IdentityAccountAvatarApplicationService(
            IdentityUserRepository identityUserRepository,
            IdentityAvatarStorage identityAvatarStorage,
            IdentityAvatarLifecycleApplicationService avatarLifecycleApplicationService,
            MessageLocalizer messageLocalizer
    ) {
        this.identityUserRepository = Objects.requireNonNull(identityUserRepository, "identityUserRepository must not be null");
        this.identityAvatarStorage = Objects.requireNonNull(identityAvatarStorage, "identityAvatarStorage must not be null");
        this.avatarLifecycleApplicationService = Objects.requireNonNull(
                avatarLifecycleApplicationService,
                "avatarLifecycleApplicationService must not be null"
        );
        this.messageLocalizer = Objects.requireNonNull(messageLocalizer, "messageLocalizer must not be null");
    }

    /**
     * Uploads and persists a new avatar for the authenticated identity account.
     *
     * @param publicUserId public user identifier from the verified access token
     * @param content avatar input stream
     * @param declaredSize multipart content length when available
     * @return persisted avatar URL
     */
    public IdentityAvatarUploadResult uploadAvatar(
            String publicUserId,
            InputStream content,
            long declaredSize
    ) {
        Objects.requireNonNull(publicUserId, "publicUserId must not be null");
        Objects.requireNonNull(content, "content must not be null");
        if (declaredSize > MAX_AVATAR_BYTES) {
            throw failure("IDENTITY_AVATAR_TOO_LARGE", "identity.avatar.file.too-large");
        }

        IdentityUser user = identityUserRepository.findByPublicUserId(publicUserId.trim())
                .orElseThrow(() -> failure("IDENTITY_ACCOUNT_PROFILE_NOT_FOUND", "identity.account.profile.not-found"));
        if (user.accountStatus() != IdentityAccountStatus.ENABLED) {
            throw failure("IDENTITY_ACCOUNT_DISABLED", "identity.account.disabled");
        }
        if (!identityAvatarStorage.isAvailable()) {
            throw failure("IDENTITY_AVATAR_STORAGE_UNAVAILABLE", "identity.avatar.storage.unavailable");
        }

        byte[] imageBytes = readBounded(content);
        IdentityAvatarFormat imageFormat = IdentityAvatarFormat.detect(imageBytes);
        if (imageFormat == null) {
            throw failure("IDENTITY_AVATAR_FORMAT_UNSUPPORTED", "identity.avatar.file.unsupported");
        }

        IdentityAvatarBinary avatar = new IdentityAvatarBinary(
                imageBytes,
                imageFormat.contentType,
                imageFormat.extension
        );
        String avatarAssetId = UUID.randomUUID().toString().replace("-", "");
        String objectKey = identityAvatarStorage.allocateObjectKey(
                user.publicUserId(),
                avatarAssetId,
                avatar.extension()
        );
        avatarLifecycleApplicationService.createPendingAvatar(user, avatar, avatarAssetId, objectKey);

        try {
            StoredIdentityAvatar storedAvatar = identityAvatarStorage.store(objectKey, avatar);
            return avatarLifecycleApplicationService.activateAvatar(user, avatarAssetId, storedAvatar);
        } catch (AccountProfileException exception) {
            log.error("Identity avatar processing failed after pending state creation, avatarAssetId={}", avatarAssetId, exception);
            markUploadFailed(avatarAssetId, exception);
            throw exception;
        } catch (RuntimeException exception) {
            log.error("Identity avatar processing failed after pending state creation, avatarAssetId={}", avatarAssetId, exception);
            markUploadFailed(avatarAssetId, exception);
            throw new AccountProfileException(
                    "IDENTITY_AVATAR_UPLOAD_FAILED",
                    messageLocalizer.resolve("identity.avatar.upload.failed"),
                    exception
            );
        }
    }

    private void markUploadFailed(String avatarAssetId, RuntimeException uploadFailure) {
        try {
            avatarLifecycleApplicationService.markUploadFailed(avatarAssetId, failureReason(uploadFailure));
        } catch (RuntimeException lifecycleFailure) {
            log.error(
                    "Identity avatar upload failure could not be persisted, avatarAssetId={}",
                    avatarAssetId,
                    lifecycleFailure
            );
        }
    }

    private String failureReason(RuntimeException exception) {
        String message = exception.getMessage();
        if (message == null || message.isBlank()) {
            return exception.getClass().getSimpleName();
        }
        return exception.getClass().getSimpleName() + ": " + message;
    }

    private byte[] readBounded(InputStream content) {
        try (InputStream inputStream = content) {
            byte[] bytes = inputStream.readNBytes(MAX_AVATAR_BYTES + 1);
            if (bytes.length == 0) {
                throw failure("IDENTITY_AVATAR_FILE_REQUIRED", "identity.avatar.file.required");
            }
            if (bytes.length > MAX_AVATAR_BYTES) {
                throw failure("IDENTITY_AVATAR_TOO_LARGE", "identity.avatar.file.too-large");
            }
            return bytes;
        } catch (IOException exception) {
            throw new AccountProfileException(
                    "IDENTITY_AVATAR_READ_FAILED",
                    messageLocalizer.resolve("identity.avatar.upload.failed"),
                    exception
            );
        }
    }

    private AccountProfileException failure(String code, String messageKey) {
        return new AccountProfileException(code, messageLocalizer.resolve(messageKey));
    }

    private enum IdentityAvatarFormat {
        JPEG("image/jpeg", "jpg"),
        PNG("image/png", "png"),
        WEBP("image/webp", "webp");

        private final String contentType;
        private final String extension;

        IdentityAvatarFormat(String contentType, String extension) {
            this.contentType = contentType;
            this.extension = extension;
        }

        private static IdentityAvatarFormat detect(byte[] bytes) {
            if (bytes.length >= 3
                    && unsigned(bytes[0]) == 0xFF
                    && unsigned(bytes[1]) == 0xD8
                    && unsigned(bytes[2]) == 0xFF) {
                return JPEG;
            }
            if (bytes.length >= 8
                    && unsigned(bytes[0]) == 0x89
                    && unsigned(bytes[1]) == 0x50
                    && unsigned(bytes[2]) == 0x4E
                    && unsigned(bytes[3]) == 0x47
                    && unsigned(bytes[4]) == 0x0D
                    && unsigned(bytes[5]) == 0x0A
                    && unsigned(bytes[6]) == 0x1A
                    && unsigned(bytes[7]) == 0x0A) {
                return PNG;
            }
            if (bytes.length >= 12
                    && ascii(bytes, 0, "RIFF")
                    && ascii(bytes, 8, "WEBP")) {
                return WEBP;
            }
            return null;
        }

        private static int unsigned(byte value) {
            return value & 0xFF;
        }

        private static boolean ascii(byte[] bytes, int offset, String expected) {
            for (int index = 0; index < expected.length(); index++) {
                if (bytes[offset + index] != (byte) expected.charAt(index)) {
                    return false;
                }
            }
            return true;
        }
    }
}
