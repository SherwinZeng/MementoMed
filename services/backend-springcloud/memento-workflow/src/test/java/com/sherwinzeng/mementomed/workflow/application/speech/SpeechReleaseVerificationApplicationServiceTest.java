package com.sherwinzeng.mementomed.workflow.application.speech;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.sherwinzeng.mementomed.workflow.domain.speech.MedicalTermAudioAssetRepository;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechConfiguration;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechRelease;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechReleaseRepository;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechReleaseStatus;

class SpeechReleaseVerificationApplicationServiceTest {
    private static final Instant NOW = Instant.parse("2026-08-18T01:00:00Z");
    private static final SpeechConfiguration CONFIGURATION = new SpeechConfiguration(
            "aliyun", "cosyvoice-v3-flash", "longxiaochun_v3", "mp3", 24000);

    @Test
    void atomicallySwitchesActivePointerAfterAllAssetsAreVerified() {
        SpeechReleaseRepository releaseRepository = mock(SpeechReleaseRepository.class);
        MedicalTermAudioAssetRepository assetRepository = mock(MedicalTermAudioAssetRepository.class);
        SpeechRelease release = verifyingRelease();
        when(releaseRepository.findByIdForUpdate("release-1")).thenReturn(Optional.of(release));
        when(assetRepository.countByReleaseId("release-1")).thenReturn(1);
        SpeechReleaseVerificationApplicationService service = service(releaseRepository, assetRepository);

        service.verifyAndActivate("release-1");

        assertThat(release.status()).isEqualTo(SpeechReleaseStatus.ACTIVATED);
        verify(releaseRepository).activate("medical-vocabulary", "release-1");
        verify(releaseRepository).update(release, 1L);
    }

    @Test
    void keepsOldPointerWhenAssetVerificationIsIncomplete() {
        SpeechReleaseRepository releaseRepository = mock(SpeechReleaseRepository.class);
        MedicalTermAudioAssetRepository assetRepository = mock(MedicalTermAudioAssetRepository.class);
        SpeechRelease release = verifyingRelease();
        when(releaseRepository.findByIdForUpdate("release-1")).thenReturn(Optional.of(release));
        when(assetRepository.countByReleaseId("release-1")).thenReturn(0);
        SpeechReleaseVerificationApplicationService service = service(releaseRepository, assetRepository);

        assertThatThrownBy(() -> service.verifyAndActivate("release-1"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("expected=1, actual=0");

        assertThat(release.status()).isEqualTo(SpeechReleaseStatus.VERIFYING);
        verify(releaseRepository, never()).activate("medical-vocabulary", "release-1");
    }

    private SpeechReleaseVerificationApplicationService service(
            SpeechReleaseRepository releaseRepository,
            MedicalTermAudioAssetRepository assetRepository
    ) {
        return new SpeechReleaseVerificationApplicationService(
                releaseRepository,
                assetRepository,
                Clock.fixed(NOW.plusSeconds(2), ZoneOffset.UTC));
    }

    private SpeechRelease verifyingRelease() {
        SpeechRelease release = SpeechRelease.create("release-1", "2026.08.18", CONFIGURATION, 1, NOW);
        release.startDispatching(1, NOW.plusSeconds(1));
        return release;
    }
}
