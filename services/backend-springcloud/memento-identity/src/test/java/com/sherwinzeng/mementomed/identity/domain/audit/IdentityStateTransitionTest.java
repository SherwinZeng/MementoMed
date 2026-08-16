package com.sherwinzeng.mementomed.identity.domain.audit;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;

import org.junit.jupiter.api.Test;

/**
 * Unit tests for bounded identity state transition audit data.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class IdentityStateTransitionTest {
    /**
     * Ensures infrastructure exception details cannot exceed the database audit boundary.
     */
    @Test
    void transitionShouldBoundLongFailureReason() {
        IdentityStateTransition transition = new IdentityStateTransition(
                null,
                "IDENTITY_AVATAR_ASSET",
                "avatar-001",
                "PENDING_UPLOAD",
                "UPLOAD_FAILED",
                "AVATAR_UPLOAD_FAILED",
                null,
                "x".repeat(1500),
                Instant.parse("2026-08-14T03:00:00Z")
        );

        assertThat(transition.reason()).hasSize(1000);
    }
}
