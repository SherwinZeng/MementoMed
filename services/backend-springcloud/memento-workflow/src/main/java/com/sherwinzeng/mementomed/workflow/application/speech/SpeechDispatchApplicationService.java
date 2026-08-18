package com.sherwinzeng.mementomed.workflow.application.speech;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sherwinzeng.mementomed.common.logging.MementoLogContext;
import com.sherwinzeng.mementomed.workflow.application.datasource.WorkflowDataSource;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechGenerationTask;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechGenerationTaskRepository;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechGenerationTaskStatus;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechRelease;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechReleaseRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * Records the local task transition after RabbitMQ confirms durable publication.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Slf4j
@Service
@WorkflowDataSource("medicalEducation")
public class SpeechDispatchApplicationService {
    private final SpeechGenerationTaskRepository taskRepository;
    private final SpeechReleaseRepository releaseRepository;
    private final Clock clock;

    @Autowired
    public SpeechDispatchApplicationService(
            SpeechGenerationTaskRepository taskRepository,
            SpeechReleaseRepository releaseRepository,
            Clock clock
    ) {
        this.taskRepository = Objects.requireNonNull(taskRepository, "taskRepository must not be null");
        this.releaseRepository = Objects.requireNonNull(releaseRepository, "releaseRepository must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    @Transactional(rollbackFor = Exception.class)
    public void markDispatched(String taskId, String traceId) {
        SpeechGenerationTask task = taskRepository.findByIdForUpdate(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Speech generation task does not exist: " + taskId));
        if (task.status() != SpeechGenerationTaskStatus.PENDING) {
            return;
        }

        SpeechRelease release = releaseRepository.findByIdForUpdate(task.releaseId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Speech release does not exist: " + task.releaseId()));
        Instant now = clock.instant();
        task.markDispatched(now);
        taskRepository.update(task);
        long expectedVersion = release.version();
        release.markGenerating(now);
        if (release.version() != expectedVersion) {
            releaseRepository.update(release, expectedVersion);
        }

        log.info("{} speech_generation_dispatched traceId={} taskId={} releaseId={} releaseStatus={}",
                MementoLogContext.LOG_TITLE,
                MementoLogContext.valueOrUnknown(traceId),
                task.taskId(),
                release.releaseId(),
                release.status());
    }
}
