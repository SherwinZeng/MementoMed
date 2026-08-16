package com.sherwinzeng.mementomed.identity.infrastructure.messaging.avatar;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.sherwinzeng.mementomed.identity.application.account.IdentityAvatarLifecycleApplicationService;
import com.sherwinzeng.mementomed.identity.domain.avatar.IdentityAvatarAsset;
import com.sherwinzeng.mementomed.identity.domain.avatar.IdentityAvatarAssetRepository;
import com.sherwinzeng.mementomed.identity.infrastructure.messaging.IdentityMessagingProperties;

/**
 * Unit tests for abandoned identity avatar upload recovery.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class IdentityAvatarRecoveryJobTest {
    /**
     * Ensures a stale pending upload enters the durable cleanup lifecycle.
     */
    @Test
    void recoveryShouldMarkStalePendingUploadAsFailed() {
        IdentityAvatarAssetRepository repository = mock(IdentityAvatarAssetRepository.class);
        IdentityAvatarLifecycleApplicationService lifecycleService = mock(
                IdentityAvatarLifecycleApplicationService.class
        );
        IdentityMessagingProperties properties = new IdentityMessagingProperties();
        properties.setAvatarPendingRecoveryTimeout(Duration.ofMinutes(2));
        properties.setAvatarRecoveryBatchSize(10);
        IdentityAvatarAsset pendingAsset = IdentityAvatarAsset.pendingUpload(
                "avatarasset001",
                23L,
                "identity/avatars/usr/avatarasset001.png",
                "image/png",
                1024,
                Instant.parse("2026-08-14T01:00:00Z")
        );
        when(repository.findPendingBefore(org.mockito.ArgumentMatchers.any(Instant.class),
                org.mockito.ArgumentMatchers.eq(10))).thenReturn(List.of(pendingAsset));
        IdentityAvatarRecoveryJob recoveryJob = new IdentityAvatarRecoveryJob(
                repository,
                lifecycleService,
                properties
        );

        recoveryJob.recoverStalePendingUploads();

        verify(lifecycleService).markUploadFailed(
                "avatarasset001",
                "Recovered stale avatar upload after service interruption"
        );
    }
}
