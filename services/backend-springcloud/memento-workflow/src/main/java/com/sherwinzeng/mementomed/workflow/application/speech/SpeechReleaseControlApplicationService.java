package com.sherwinzeng.mementomed.workflow.application.speech;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sherwinzeng.mementomed.common.logging.MementoLogContext;
import com.sherwinzeng.mementomed.workflow.application.datasource.WorkflowDataSource;
import com.sherwinzeng.mementomed.workflow.application.event.WorkflowDomainEventCancellation;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechGenerationTaskRepository;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechRelease;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechReleaseRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * Controls exceptional release lifecycle transitions without exposing a public workflow API.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Slf4j
@Service
@WorkflowDataSource("medicalEducation")
public class SpeechReleaseControlApplicationService {
    private final SpeechReleaseRepository releaseRepository;
    private final SpeechGenerationTaskRepository taskRepository;
    private final WorkflowDomainEventCancellation eventCancellation;
    private final Clock clock;

    @Autowired
    public SpeechReleaseControlApplicationService(
            SpeechReleaseRepository releaseRepository,
            SpeechGenerationTaskRepository taskRepository,
            WorkflowDomainEventCancellation eventCancellation,
            Clock clock
    ) {
        this.releaseRepository = Objects.requireNonNull(releaseRepository, "releaseRepository must not be null");
        this.taskRepository = Objects.requireNonNull(taskRepository, "taskRepository must not be null");
        this.eventCancellation = Objects.requireNonNull(eventCancellation, "eventCancellation must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    @Transactional(rollbackFor = Exception.class)
    public void cancelRelease(String releaseId, String traceId) {
        Instant cancelledAt = clock.instant();
        int cancelledTasks = taskRepository.cancelIncompleteByReleaseId(releaseId, cancelledAt);
        SpeechRelease release = releaseRepository.findByIdForUpdate(releaseId)
                .orElseThrow(() -> new IllegalArgumentException("Speech release does not exist: " + releaseId));
        long expectedVersion = release.version();
        release.cancel(cancelledAt);
        if (release.version() != expectedVersion) {
            releaseRepository.update(release, expectedVersion);
        }
        int cancelledEvents = eventCancellation.cancelPendingGenerationEvents(releaseId, cancelledAt);
        log.warn("{} speech_release_cancelled traceId={} releaseId={} releaseVersion={} "
                        + "cancelledTasks={} cancelledEvents={}",
                MementoLogContext.LOG_TITLE,
                MementoLogContext.valueOrUnknown(traceId),
                release.releaseId(),
                release.releaseVersion(),
                cancelledTasks,
                cancelledEvents);
    }
}
