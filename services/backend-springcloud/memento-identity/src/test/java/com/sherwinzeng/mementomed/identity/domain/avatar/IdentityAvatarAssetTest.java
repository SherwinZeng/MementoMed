package com.sherwinzeng.mementomed.identity.domain.avatar;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;

import org.junit.jupiter.api.Test;

/**
 * Unit tests for identity avatar state-machine invariants.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class IdentityAvatarAssetTest {
    /**
     * Ensures only explicitly allowed avatar transitions are accepted.
     */
    @Test
    void stateMachineShouldRejectRetirementBeforeActivation() {
        IdentityAvatarAsset pendingAsset = pendingAsset();

        assertThatThrownBy(() -> pendingAsset.requestRetirement(Instant.now()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("expected ACTIVE");
    }

    /**
     * Ensures a normal replacement follows the complete managed lifecycle.
     */
    @Test
    void stateMachineShouldCompleteManagedRetirement() {
        IdentityAvatarAsset activeAsset = pendingAsset().activate(
                "https://cdn.mingmingzeng.com/avatar.png",
                Instant.parse("2026-08-14T02:00:00Z")
        );

        IdentityAvatarAsset retiredAsset = activeAsset
                .requestRetirement(Instant.parse("2026-08-14T03:00:00Z"))
                .retire(Instant.parse("2026-08-14T03:01:00Z"));

        assertThat(retiredAsset.status()).isEqualTo(IdentityAvatarAssetStatus.RETIRED);
        assertThat(retiredAsset.retiredAt()).isEqualTo(Instant.parse("2026-08-14T03:01:00Z"));
    }

    private IdentityAvatarAsset pendingAsset() {
        return IdentityAvatarAsset.pendingUpload(
                "avatarasset001",
                17L,
                "identity/avatars/usr/avatarasset001.png",
                "image/png",
                1024,
                Instant.parse("2026-08-14T01:00:00Z")
        );
    }
}
