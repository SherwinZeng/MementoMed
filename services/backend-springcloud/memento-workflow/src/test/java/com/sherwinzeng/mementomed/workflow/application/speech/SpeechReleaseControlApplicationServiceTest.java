package com.sherwinzeng.mementomed.workflow.application.speech;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import com.sherwinzeng.mementomed.workflow.application.event.WorkflowDomainEventCancellation;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechConfiguration;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechGenerationTaskRepository;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechRelease;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechReleaseRepository;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechReleaseStatus;

class SpeechReleaseControlApplicationServiceTest {
    private static final Instant NOW = Instant.parse("2026-08-18T01:00:00Z");

    @Test
    void cancelsTasksAndUnpublishedEventsInConsistentLockOrder() {
        SpeechReleaseRepository releaseRepository = mock(SpeechReleaseRepository.class);
        SpeechGenerationTaskRepository taskRepository = mock(SpeechGenerationTaskRepository.class);
        WorkflowDomainEventCancellation eventCancellation = mock(WorkflowDomainEventCancellation.class);
        SpeechRelease release = SpeechRelease.create(
                "release-1",
                "2026.08.18",
                new SpeechConfiguration(
                        "aliyun", "cosyvoice-v3-flash", "longxiaochun_v3", "mp3", 24000),
                2,
                NOW);
        release.startDispatching(0, NOW.plusSeconds(1));
        when(taskRepository.cancelIncompleteByReleaseId("release-1", NOW.plusSeconds(2))).thenReturn(2);
        when(releaseRepository.findByIdForUpdate("release-1")).thenReturn(Optional.of(release));
        when(eventCancellation.cancelPendingGenerationEvents("release-1", NOW.plusSeconds(2))).thenReturn(2);
        SpeechReleaseControlApplicationService service = new SpeechReleaseControlApplicationService(
                releaseRepository,
                taskRepository,
                eventCancellation,
                Clock.fixed(NOW.plusSeconds(2), ZoneOffset.UTC));

        service.cancelRelease("release-1", "trace-1");

        assertThat(release.status()).isEqualTo(SpeechReleaseStatus.CANCELLED);
        verify(releaseRepository).update(release, 1L);
        InOrder order = inOrder(taskRepository, releaseRepository, eventCancellation);
        order.verify(taskRepository).cancelIncompleteByReleaseId("release-1", NOW.plusSeconds(2));
        order.verify(releaseRepository).findByIdForUpdate("release-1");
        order.verify(releaseRepository).update(release, 1L);
        order.verify(eventCancellation).cancelPendingGenerationEvents("release-1", NOW.plusSeconds(2));
    }
}
