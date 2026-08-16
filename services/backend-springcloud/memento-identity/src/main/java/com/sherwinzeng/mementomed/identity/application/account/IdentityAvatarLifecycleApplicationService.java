package com.sherwinzeng.mementomed.identity.application.account;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sherwinzeng.mementomed.event.DomainEventEnvelope;
import com.sherwinzeng.mementomed.identity.application.account.event.AvatarRetirementRequestedEvent;
import com.sherwinzeng.mementomed.identity.application.account.event.IdentityAvatarEventTypes;
import com.sherwinzeng.mementomed.identity.application.event.IdentityDomainEventOutbox;
import com.sherwinzeng.mementomed.identity.domain.audit.IdentityStateTransition;
import com.sherwinzeng.mementomed.identity.domain.audit.IdentityStateTransitionRepository;
import com.sherwinzeng.mementomed.identity.domain.avatar.IdentityAvatarAsset;
import com.sherwinzeng.mementomed.identity.domain.avatar.IdentityAvatarAssetRepository;
import com.sherwinzeng.mementomed.identity.domain.avatar.IdentityAvatarAssetStatus;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUser;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUserRepository;

/**
 * Transaction boundary for identity avatar state transitions and reliable event creation.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Service
public class IdentityAvatarLifecycleApplicationService {
    private static final String AVATAR_AGGREGATE_TYPE = "IDENTITY_AVATAR_ASSET";

    private final IdentityAvatarAssetRepository avatarAssetRepository;
    private final IdentityUserRepository identityUserRepository;
    private final IdentityStateTransitionRepository transitionRepository;
    private final IdentityDomainEventOutbox domainEventOutbox;

    @Autowired
    public IdentityAvatarLifecycleApplicationService(
            IdentityAvatarAssetRepository avatarAssetRepository,
            IdentityUserRepository identityUserRepository,
            IdentityStateTransitionRepository transitionRepository,
            IdentityDomainEventOutbox domainEventOutbox
    ) {
        this.avatarAssetRepository = Objects.requireNonNull(
                avatarAssetRepository,
                "avatarAssetRepository must not be null"
        );
        this.identityUserRepository = Objects.requireNonNull(
                identityUserRepository,
                "identityUserRepository must not be null"
        );
        this.transitionRepository = Objects.requireNonNull(
                transitionRepository,
                "transitionRepository must not be null"
        );
        this.domainEventOutbox = Objects.requireNonNull(domainEventOutbox, "domainEventOutbox must not be null");
    }

    /**
     * Persists a pending avatar before any external OSS operation begins.
     *
     * @param user owning identity user
     * @param avatar verified avatar binary
     * @param avatarAssetId stable avatar asset identifier
     * @param objectKey preallocated identity-owned object key
     * @return persisted pending avatar asset
     */
    @Transactional(rollbackFor = Exception.class)
    public IdentityAvatarAsset createPendingAvatar(
            IdentityUser user,
            IdentityAvatarBinary avatar,
            String avatarAssetId,
            String objectKey
    ) {
        Objects.requireNonNull(user, "user must not be null");
        Objects.requireNonNull(user.id(), "user.id must not be null");
        Objects.requireNonNull(avatar, "avatar must not be null");
        Instant now = Instant.now();
        IdentityAvatarAsset pendingAsset = IdentityAvatarAsset.pendingUpload(
                avatarAssetId,
                user.id(),
                objectKey,
                avatar.contentType(),
                avatar.content().length,
                now
        );
        IdentityAvatarAsset savedAsset = avatarAssetRepository.save(pendingAsset);
        appendTransition(null, savedAsset.status(), savedAsset.assetId(), "AVATAR_UPLOAD_REQUESTED", null, null, now);
        return savedAsset;
    }

    /**
     * Activates a stored avatar, retires the previous avatar, and appends an outbox event atomically.
     *
     * @param user owning identity user
     * @param avatarAssetId pending avatar asset identifier
     * @param storedAvatar durable OSS location
     * @return activated avatar URL
     */
    @Transactional(rollbackFor = Exception.class)
    public IdentityAvatarUploadResult activateAvatar(
            IdentityUser user,
            String avatarAssetId,
            StoredIdentityAvatar storedAvatar
    ) {
        Objects.requireNonNull(user, "user must not be null");
        Objects.requireNonNull(storedAvatar, "storedAvatar must not be null");
        IdentityAvatarAsset pendingAsset = requireAsset(avatarAssetId);
        Instant now = Instant.now();

        Optional<IdentityAvatarAsset> previousActive = avatarAssetRepository.findActiveByUserId(user.id());
        if (previousActive.isPresent()) {
            IdentityAvatarAsset previousAsset = previousActive.orElseThrow();
            IdentityAvatarAsset retirementPending = previousAsset.requestRetirement(now);
            avatarAssetRepository.save(retirementPending);

            AvatarRetirementRequestedEvent payload = new AvatarRetirementRequestedEvent(
                    retirementPending.assetId(),
                    user.publicUserId(),
                    now
            );
            DomainEventEnvelope<AvatarRetirementRequestedEvent> event = DomainEventEnvelope.create(
                    IdentityAvatarEventTypes.RETIREMENT_REQUESTED,
                    1,
                    AVATAR_AGGREGATE_TYPE,
                    retirementPending.assetId(),
                    currentTraceId(),
                    payload
            );
            appendTransition(
                    previousAsset.status(),
                    retirementPending.status(),
                    retirementPending.assetId(),
                    "AVATAR_REPLACED",
                    event.eventId(),
                    null,
                    now
            );
            domainEventOutbox.append(event);
        }

        IdentityAvatarAsset activeAsset = pendingAsset.activate(storedAvatar.publicUrl(), now);
        avatarAssetRepository.save(activeAsset);
        appendTransition(
                pendingAsset.status(),
                activeAsset.status(),
                activeAsset.assetId(),
                "AVATAR_ACTIVATED",
                null,
                null,
                now
        );
        IdentityUser savedUser = identityUserRepository.save(user.changeAvatar(storedAvatar.publicUrl()));
        return new IdentityAvatarUploadResult(savedUser.avatarUrl());
    }

    /**
     * Marks a pending avatar upload as failed.
     *
     * @param avatarAssetId pending avatar asset identifier
     * @param reason bounded failure description
     */
    @Transactional(rollbackFor = Exception.class)
    public void markUploadFailed(String avatarAssetId, String reason) {
        IdentityAvatarAsset asset = requireAsset(avatarAssetId);
        if (asset.status() != IdentityAvatarAssetStatus.PENDING_UPLOAD) {
            return;
        }
        Instant now = Instant.now();
        IdentityAvatarAsset failedAsset = asset.markUploadFailed(reason, now);
        avatarAssetRepository.save(failedAsset);
        IdentityUser user = identityUserRepository.findById(asset.userId())
                .orElseThrow(() -> new IllegalStateException("Identity user was not found: " + asset.userId()));
        AvatarRetirementRequestedEvent payload = new AvatarRetirementRequestedEvent(
                failedAsset.assetId(),
                user.publicUserId(),
                now
        );
        DomainEventEnvelope<AvatarRetirementRequestedEvent> event = DomainEventEnvelope.create(
                IdentityAvatarEventTypes.RETIREMENT_REQUESTED,
                1,
                AVATAR_AGGREGATE_TYPE,
                failedAsset.assetId(),
                currentTraceId(),
                payload
        );
        appendTransition(
                asset.status(),
                failedAsset.status(),
                asset.assetId(),
                "AVATAR_UPLOAD_FAILED",
                event.eventId(),
                reason,
                now
        );
        domainEventOutbox.append(event);
    }

    /**
     * Returns an avatar that is eligible for asynchronous retirement.
     *
     * @param avatarAssetId avatar asset identifier
     * @return retirement target when deletion is still required
     */
    @Transactional(readOnly = true)
    public Optional<IdentityAvatarAsset> findRetirementTarget(String avatarAssetId) {
        return avatarAssetRepository.findByAssetId(avatarAssetId)
                .filter(asset -> asset.status() == IdentityAvatarAssetStatus.RETIREMENT_PENDING
                        || asset.status() == IdentityAvatarAssetStatus.UPLOAD_FAILED);
    }

    /**
     * Completes an idempotent avatar retirement transition.
     *
     * @param avatarAssetId avatar asset identifier
     * @param domainEventId event that initiated retirement
     */
    @Transactional(rollbackFor = Exception.class)
    public void completeRetirement(String avatarAssetId, String domainEventId) {
        IdentityAvatarAsset asset = requireAsset(avatarAssetId);
        if (asset.status() == IdentityAvatarAssetStatus.RETIRED) {
            return;
        }
        Instant now = Instant.now();
        IdentityAvatarAsset retiredAsset = asset.retire(now);
        avatarAssetRepository.save(retiredAsset);
        appendTransition(
                asset.status(),
                retiredAsset.status(),
                asset.assetId(),
                "AVATAR_OBJECT_DELETED",
                domainEventId,
                null,
                now
        );
    }

    /**
     * Marks terminal retirement failure after message retries are exhausted.
     *
     * @param avatarAssetId avatar asset identifier
     * @param domainEventId event that initiated retirement
     * @param reason bounded failure description
     */
    @Transactional(rollbackFor = Exception.class)
    public void markRetirementFailed(String avatarAssetId, String domainEventId, String reason) {
        IdentityAvatarAsset asset = requireAsset(avatarAssetId);
        if (asset.status() != IdentityAvatarAssetStatus.RETIREMENT_PENDING
                && asset.status() != IdentityAvatarAssetStatus.UPLOAD_FAILED) {
            return;
        }
        Instant now = Instant.now();
        IdentityAvatarAsset failedAsset = asset.markRetirementFailed(reason, now);
        avatarAssetRepository.save(failedAsset);
        appendTransition(
                asset.status(),
                failedAsset.status(),
                asset.assetId(),
                "AVATAR_RETIREMENT_EXHAUSTED",
                domainEventId,
                reason,
                now
        );
    }

    private IdentityAvatarAsset requireAsset(String avatarAssetId) {
        Objects.requireNonNull(avatarAssetId, "avatarAssetId must not be null");
        return avatarAssetRepository.findByAssetId(avatarAssetId.trim())
                .orElseThrow(() -> new IllegalStateException("Identity avatar asset was not found: " + avatarAssetId));
    }

    private void appendTransition(
            IdentityAvatarAssetStatus fromState,
            IdentityAvatarAssetStatus toState,
            String aggregateId,
            String transitionEvent,
            String domainEventId,
            String reason,
            Instant occurredAt
    ) {
        transitionRepository.append(new IdentityStateTransition(
                null,
                AVATAR_AGGREGATE_TYPE,
                aggregateId,
                fromState == null ? null : fromState.name(),
                toState.name(),
                transitionEvent,
                domainEventId,
                reason,
                occurredAt
        ));
    }

    private String currentTraceId() {
        String traceId = MDC.get("traceId");
        return traceId == null ? "" : traceId;
    }
}
