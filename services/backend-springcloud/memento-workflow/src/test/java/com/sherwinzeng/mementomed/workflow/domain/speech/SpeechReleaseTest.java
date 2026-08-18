package com.sherwinzeng.mementomed.workflow.domain.speech;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;

import org.junit.jupiter.api.Test;

class SpeechReleaseTest {
    private static final Instant CREATED_AT = Instant.parse("2026-08-18T01:00:00Z");
    private static final SpeechConfiguration CONFIGURATION = new SpeechConfiguration(
            "aliyun", "cosyvoice-v3-flash", "longxiaochun_v3", "mp3", 24000);

    @Test
    void followsVersionedPublicationStateMachine() {
        SpeechRelease release = SpeechRelease.create("release-id", "2026.08.18", CONFIGURATION, 2, CREATED_AT);

        release.startDispatching(1, CREATED_AT.plusSeconds(1));
        release.markGenerating(CREATED_AT.plusSeconds(2));
        release.recordGenerated(CREATED_AT.plusSeconds(3));
        release.activate(CREATED_AT.plusSeconds(4));

        assertThat(release.status()).isEqualTo(SpeechReleaseStatus.ACTIVATED);
        assertThat(release.readyTaskCount()).isEqualTo(2);
        assertThat(release.activatedAt()).isEqualTo(CREATED_AT.plusSeconds(4));
        assertThat(release.version()).isEqualTo(4);
    }

    @Test
    void preservesOldReleaseByRejectingPartialActivation() {
        SpeechRelease release = SpeechRelease.create("release-id", "2026.08.18", CONFIGURATION, 2, CREATED_AT);
        release.startDispatching(0, CREATED_AT.plusSeconds(1));
        release.recordGenerated(CREATED_AT.plusSeconds(2));
        release.recordFailure(CREATED_AT.plusSeconds(3));

        assertThat(release.status()).isEqualTo(SpeechReleaseStatus.PARTIAL_FAILED);
        assertThatThrownBy(() -> release.activate(CREATED_AT.plusSeconds(4)))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void supportsCancellationBeforeActivationButNeverAfterPublication() {
        SpeechRelease cancelled = SpeechRelease.create(
                "release-cancelled", "2026.08.19", CONFIGURATION, 1, CREATED_AT);
        cancelled.startDispatching(0, CREATED_AT.plusSeconds(1));
        cancelled.cancel(CREATED_AT.plusSeconds(2));

        assertThat(cancelled.status()).isEqualTo(SpeechReleaseStatus.CANCELLED);

        SpeechRelease activated = SpeechRelease.create(
                "release-active", "2026.08.20", CONFIGURATION, 1, CREATED_AT);
        activated.startDispatching(1, CREATED_AT.plusSeconds(1));
        activated.activate(CREATED_AT.plusSeconds(2));
        assertThatThrownBy(() -> activated.cancel(CREATED_AT.plusSeconds(3)))
                .isInstanceOf(IllegalStateException.class);
    }
}
