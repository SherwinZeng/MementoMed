package com.sherwinzeng.mementomed.identity.infrastructure.messaging.avatar;

import java.time.Instant;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.sherwinzeng.mementomed.identity.application.account.IdentityAvatarLifecycleApplicationService;
import com.sherwinzeng.mementomed.identity.domain.avatar.IdentityAvatarAsset;
import com.sherwinzeng.mementomed.identity.domain.avatar.IdentityAvatarAssetRepository;
import com.sherwinzeng.mementomed.identity.infrastructure.messaging.IdentityMessagingProperties;

import lombok.extern.slf4j.Slf4j;

/**
 * Recovers pending avatar uploads abandoned by process or transaction failures.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Slf4j
@Component
@ConditionalOnProperty(
        prefix = "memento.identity.messaging",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class IdentityAvatarRecoveryJob {
    private static final String RECOVERY_REASON = "Recovered stale avatar upload after service interruption";

    private final IdentityAvatarAssetRepository avatarAssetRepository;
    private final IdentityAvatarLifecycleApplicationService avatarLifecycleApplicationService;
    private final IdentityMessagingProperties properties;

    @Autowired
    public IdentityAvatarRecoveryJob(
            IdentityAvatarAssetRepository avatarAssetRepository,
            IdentityAvatarLifecycleApplicationService avatarLifecycleApplicationService,
            IdentityMessagingProperties properties
    ) {
        this.avatarAssetRepository = Objects.requireNonNull(
                avatarAssetRepository,
                "avatarAssetRepository must not be null"
        );
        this.avatarLifecycleApplicationService = Objects.requireNonNull(
                avatarLifecycleApplicationService,
                "avatarLifecycleApplicationService must not be null"
        );
        this.properties = Objects.requireNonNull(properties, "properties must not be null");
    }

    /**
     * Converts stale pending uploads into durable asynchronous cleanup requests.
     */
    @Scheduled(fixedDelayString = "${memento.identity.messaging.avatar-recovery-poll-interval:30s}")
    public void recoverStalePendingUploads() {
        Instant staleBefore = Instant.now().minus(properties.getAvatarPendingRecoveryTimeout());
        for (IdentityAvatarAsset avatarAsset : avatarAssetRepository.findPendingBefore(
                staleBefore,
                properties.getAvatarRecoveryBatchSize()
        )) {
            try {
                avatarLifecycleApplicationService.markUploadFailed(avatarAsset.assetId(), RECOVERY_REASON);
                log.warn("Recovered stale identity avatar upload, avatarAssetId={}", avatarAsset.assetId());
            } catch (RuntimeException exception) {
                log.error(
                        "Stale identity avatar upload recovery failed, avatarAssetId={}",
                        avatarAsset.assetId(),
                        exception
                );
            }
        }
    }
}
