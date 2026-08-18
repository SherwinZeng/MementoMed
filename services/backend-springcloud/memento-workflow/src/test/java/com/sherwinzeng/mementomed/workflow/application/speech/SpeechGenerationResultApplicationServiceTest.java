package com.sherwinzeng.mementomed.workflow.application.speech;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Collection;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.sherwinzeng.mementomed.event.speech.SpeechAssetGeneratedPayload;
import com.sherwinzeng.mementomed.event.speech.SpeechEventTypes;
import com.sherwinzeng.mementomed.workflow.application.event.WorkflowInbox;
import com.sherwinzeng.mementomed.workflow.domain.speech.MedicalTermAudioAsset;
import com.sherwinzeng.mementomed.workflow.domain.speech.MedicalTermAudioAssetRepository;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechConfiguration;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechGenerationTask;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechGenerationTaskRepository;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechGenerationTaskStatus;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechRelease;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechReleaseRepository;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechReleaseStatus;

class SpeechGenerationResultApplicationServiceTest {
    private static final Instant NOW = Instant.parse("2026-08-18T01:00:00Z");
    private static final SpeechConfiguration CONFIGURATION = new SpeechConfiguration(
            "aliyun", "cosyvoice-v3-flash", "longxiaochun_v3", "mp3", 24000);

    @Test
    void persistsFinalResultAndDurablyAdvancesReleaseToVerification() {
        WorkflowInbox inbox = mock(WorkflowInbox.class);
        SpeechReleaseRepository releaseRepository = mock(SpeechReleaseRepository.class);
        SpeechGenerationTaskRepository taskRepository = mock(SpeechGenerationTaskRepository.class);
        MedicalTermAudioAssetRepository assetRepository = mock(MedicalTermAudioAssetRepository.class);
        String contentHash = com.sherwinzeng.mementomed.workflow.domain.speech.SpeechContentFingerprint
                .sha256("myocardial infarction", CONFIGURATION);
        SpeechGenerationTask task = SpeechGenerationTask.create(
                "task-1", "release-1", 6088L, "myocardial infarction", contentHash, "object-key", NOW);
        task.markDispatched(NOW.plusSeconds(1));
        SpeechRelease release = SpeechRelease.create(
                "release-1", "2026.08.18", CONFIGURATION, 1, NOW);
        release.startDispatching(0, NOW.plusSeconds(1));
        release.markGenerating(NOW.plusSeconds(2));
        when(inbox.begin("event-1", SpeechEventTypes.ASSET_GENERATED, "task-1")).thenReturn(true);
        when(taskRepository.findByIdForUpdate("task-1")).thenReturn(Optional.of(task));
        when(releaseRepository.findByIdForUpdate("release-1")).thenReturn(Optional.of(release));
        SpeechGenerationResultApplicationService service = new SpeechGenerationResultApplicationService(
                inbox,
                releaseRepository,
                taskRepository,
                assetRepository,
                Clock.fixed(NOW.plusSeconds(3), ZoneOffset.UTC));

        service.recordGenerated(
                "event-1",
                SpeechEventTypes.ASSET_GENERATED,
                "trace-1",
                new SpeechAssetGeneratedPayload(
                        "task-1",
                        "2026.08.18",
                        6088L,
                        "myocardial infarction",
                        "aliyun",
                        "cosyvoice-v3-flash",
                        "longxiaochun_v3",
                        "mp3",
                        24000,
                        contentHash,
                        "object-key",
                        "etag",
                        "checksum",
                        2048,
                        900,
                        "provider-request-1"));

        assertThat(task.status()).isEqualTo(SpeechGenerationTaskStatus.SUCCEEDED);
        assertThat(release.status()).isEqualTo(SpeechReleaseStatus.VERIFYING);
        ArgumentCaptor<Collection<MedicalTermAudioAsset>> assets = assetCaptor();
        verify(assetRepository).insertAll(assets.capture());
        assertThat(assets.getValue()).singleElement().satisfies(asset -> {
            assertThat(asset.termId()).isEqualTo(6088L);
            assertThat(asset.objectKey()).isEqualTo("object-key");
        });
        verify(inbox).markProcessed("event-1");
        verify(taskRepository).update(task);
        verify(releaseRepository).update(any(SpeechRelease.class), any(Long.class));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private ArgumentCaptor<Collection<MedicalTermAudioAsset>> assetCaptor() {
        return (ArgumentCaptor) ArgumentCaptor.forClass(Collection.class);
    }
}
