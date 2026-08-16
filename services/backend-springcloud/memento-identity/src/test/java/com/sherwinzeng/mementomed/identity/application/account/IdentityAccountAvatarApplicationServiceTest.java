package com.sherwinzeng.mementomed.identity.application.account;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayInputStream;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.sherwinzeng.mementomed.common.application.i18n.MessageLocalizer;
import com.sherwinzeng.mementomed.event.DomainEventEnvelope;
import com.sherwinzeng.mementomed.identity.application.event.IdentityDomainEventOutbox;
import com.sherwinzeng.mementomed.identity.domain.audit.IdentityStateTransition;
import com.sherwinzeng.mementomed.identity.domain.audit.IdentityStateTransitionRepository;
import com.sherwinzeng.mementomed.identity.domain.avatar.IdentityAvatarAsset;
import com.sherwinzeng.mementomed.identity.domain.avatar.IdentityAvatarAssetRepository;
import com.sherwinzeng.mementomed.identity.domain.avatar.IdentityAvatarAssetStatus;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityAccountStatus;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUser;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUserRepository;

/**
 * Unit tests for identity avatar validation, lifecycle transitions, and reliable events.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class IdentityAccountAvatarApplicationServiceTest {
    /**
     * Ensures a verified avatar becomes the user's active managed asset.
     */
    @Test
    void uploadAvatarShouldActivateStoredAvatar() {
        AvatarTestContext context = new AvatarTestContext();
        byte[] png = pngBytes();

        IdentityAvatarUploadResult result = context.service.uploadAvatar(
                "usr_avatar_001",
                new ByteArrayInputStream(png),
                png.length
        );

        assertThat(result.avatarUrl()).startsWith("https://cdn.mingmingzeng.com/identity/avatars/");
        assertThat(context.userRepository.user.avatarUrl()).isEqualTo(result.avatarUrl());
        assertThat(context.avatarRepository.findActiveByUserId(17L))
                .get()
                .extracting(IdentityAvatarAsset::status)
                .isEqualTo(IdentityAvatarAssetStatus.ACTIVE);
        assertThat(context.avatarStorage.lastAvatar.contentType()).isEqualTo("image/png");
        assertThat(context.transitions).extracting(IdentityStateTransition::transitionEvent)
                .containsExactly("AVATAR_UPLOAD_REQUESTED", "AVATAR_ACTIVATED");
        assertThat(context.outboxEvents).isEmpty();
    }

    /**
     * Ensures replacing an avatar atomically retires the old asset and appends an outbox event.
     */
    @Test
    void uploadAvatarShouldRequestPreviousAvatarRetirement() {
        AvatarTestContext context = new AvatarTestContext();
        byte[] png = pngBytes();
        context.service.uploadAvatar("usr_avatar_001", new ByteArrayInputStream(png), png.length);
        String previousAssetId = context.avatarRepository.findActiveByUserId(17L).orElseThrow().assetId();

        IdentityAvatarUploadResult replacement = context.service.uploadAvatar(
                "usr_avatar_001",
                new ByteArrayInputStream(png),
                png.length
        );

        assertThat(context.avatarRepository.findByAssetId(previousAssetId).orElseThrow().status())
                .isEqualTo(IdentityAvatarAssetStatus.RETIREMENT_PENDING);
        assertThat(context.avatarRepository.findActiveByUserId(17L).orElseThrow().publicUrl())
                .isEqualTo(replacement.avatarUrl());
        assertThat(context.outboxEvents).hasSize(1);
        assertThat(context.outboxEvents.get(0).eventType())
                .isEqualTo("identity.avatar.retirement-requested.v1");
    }

    /**
     * Ensures partial external uploads receive a durable asynchronous cleanup request.
     */
    @Test
    void uploadAvatarShouldScheduleCleanupWhenStorageFails() {
        AvatarTestContext context = new AvatarTestContext();
        context.avatarStorage.rejectUploads = true;
        byte[] png = pngBytes();

        assertThatThrownBy(() -> context.service.uploadAvatar(
                "usr_avatar_001",
                new ByteArrayInputStream(png),
                png.length
        )).isInstanceOf(AccountProfileException.class);

        assertThat(context.avatarRepository.assets).singleElement()
                .extracting(IdentityAvatarAsset::status)
                .isEqualTo(IdentityAvatarAssetStatus.UPLOAD_FAILED);
        assertThat(context.outboxEvents).hasSize(1);
    }

    /**
     * Ensures renamed or unsupported files are rejected from their binary signature.
     */
    @Test
    void uploadAvatarShouldRejectUnsupportedBinarySignature() {
        AvatarTestContext context = new AvatarTestContext();

        assertThatThrownBy(() -> context.service.uploadAvatar(
                "usr_avatar_001",
                new ByteArrayInputStream("not-an-image".getBytes()),
                12
        ))
                .isInstanceOf(AccountProfileException.class)
                .extracting(exception -> ((AccountProfileException) exception).code())
                .isEqualTo("IDENTITY_AVATAR_FORMAT_UNSUPPORTED");
    }

    private static byte[] pngBytes() {
        return new byte[]{
                (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0x01
        };
    }

    private static final class AvatarTestContext {
        private final InMemoryIdentityUserRepository userRepository = new InMemoryIdentityUserRepository(activeUser());
        private final InMemoryAvatarAssetRepository avatarRepository = new InMemoryAvatarAssetRepository();
        private final RecordingAvatarStorage avatarStorage = new RecordingAvatarStorage();
        private final List<IdentityStateTransition> transitions = new ArrayList<>();
        private final List<DomainEventEnvelope<?>> outboxEvents = new ArrayList<>();
        private final IdentityAccountAvatarApplicationService service;

        private AvatarTestContext() {
            IdentityStateTransitionRepository transitionRepository = transitions::add;
            IdentityDomainEventOutbox domainEventOutbox = outboxEvents::add;
            IdentityAvatarLifecycleApplicationService lifecycleService = new IdentityAvatarLifecycleApplicationService(
                    avatarRepository,
                    userRepository,
                    transitionRepository,
                    domainEventOutbox
            );
            service = new IdentityAccountAvatarApplicationService(
                    userRepository,
                    avatarStorage,
                    lifecycleService,
                    echoingMessageLocalizer()
            );
        }
    }

    private static IdentityUser activeUser() {
        return new IdentityUser(
                17L,
                "usr_avatar_001",
                "Memento Med Learner",
                null,
                IdentityAccountStatus.ENABLED,
                "PHONE",
                Instant.parse("2026-08-14T01:00:00Z")
        );
    }

    private static MessageLocalizer echoingMessageLocalizer() {
        return (messageKey, arguments) -> messageKey;
    }

    private static final class InMemoryIdentityUserRepository implements IdentityUserRepository {
        private IdentityUser user;

        private InMemoryIdentityUserRepository(IdentityUser user) {
            this.user = user;
        }

        @Override
        public Optional<IdentityUser> findById(Long userId) {
            return user.id().equals(userId) ? Optional.of(user) : Optional.empty();
        }

        @Override
        public Optional<IdentityUser> findByPublicUserId(String publicUserId) {
            return user.publicUserId().equals(publicUserId.trim()) ? Optional.of(user) : Optional.empty();
        }

        @Override
        public IdentityUser save(IdentityUser user) {
            this.user = user;
            return user;
        }
    }

    private static final class InMemoryAvatarAssetRepository implements IdentityAvatarAssetRepository {
        private final List<IdentityAvatarAsset> assets = new ArrayList<>();
        private long nextId = 1L;

        @Override
        public Optional<IdentityAvatarAsset> findByAssetId(String assetId) {
            return assets.stream().filter(asset -> asset.assetId().equals(assetId)).findFirst();
        }

        @Override
        public Optional<IdentityAvatarAsset> findActiveByUserId(Long userId) {
            return assets.stream()
                    .filter(asset -> asset.userId().equals(userId))
                    .filter(asset -> asset.status() == IdentityAvatarAssetStatus.ACTIVE)
                    .findFirst();
        }

        @Override
        public List<IdentityAvatarAsset> findPendingBefore(Instant staleBefore, int limit) {
            return assets.stream()
                    .filter(asset -> asset.status() == IdentityAvatarAssetStatus.PENDING_UPLOAD)
                    .filter(asset -> !asset.updatedAt().isAfter(staleBefore))
                    .limit(limit)
                    .toList();
        }

        @Override
        public IdentityAvatarAsset save(IdentityAvatarAsset avatarAsset) {
            IdentityAvatarAsset savedAsset = avatarAsset.id() == null
                    ? copyWithId(avatarAsset, nextId++)
                    : avatarAsset;
            assets.removeIf(asset -> asset.assetId().equals(savedAsset.assetId()));
            assets.add(savedAsset);
            return savedAsset;
        }

        private IdentityAvatarAsset copyWithId(IdentityAvatarAsset asset, Long id) {
            return new IdentityAvatarAsset(
                    id,
                    asset.assetId(),
                    asset.userId(),
                    asset.objectKey(),
                    asset.publicUrl(),
                    asset.contentType(),
                    asset.contentLength(),
                    asset.status(),
                    asset.failureReason(),
                    asset.version(),
                    asset.activatedAt(),
                    asset.retirementRequestedAt(),
                    asset.retiredAt(),
                    asset.createdAt(),
                    asset.updatedAt()
            );
        }
    }

    private static final class RecordingAvatarStorage implements IdentityAvatarStorage {
        private IdentityAvatarBinary lastAvatar;
        private boolean rejectUploads;

        @Override
        public boolean isAvailable() {
            return true;
        }

        @Override
        public String allocateObjectKey(String publicUserId, String avatarAssetId, String extension) {
            return "identity/avatars/" + publicUserId + "/" + avatarAssetId + "." + extension;
        }

        @Override
        public StoredIdentityAvatar store(String objectKey, IdentityAvatarBinary avatar) {
            this.lastAvatar = avatar;
            if (rejectUploads) {
                throw new IllegalStateException("simulated OSS failure");
            }
            return new StoredIdentityAvatar(
                    objectKey,
                    "https://cdn.mingmingzeng.com/" + objectKey
            );
        }

        @Override
        public void delete(String objectKey) {
        }
    }
}
