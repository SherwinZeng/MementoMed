package com.sherwinzeng.mementomed.education.infrastructure.async;

import java.time.Clock;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.sherwinzeng.mementomed.common.logging.MementoLogContext;
import com.sherwinzeng.mementomed.education.application.common.EducationConflictException;
import com.sherwinzeng.mementomed.education.application.common.EducationNotFoundException;
import com.sherwinzeng.mementomed.education.application.session.StudyFeedbackBatchProcessingService;
import com.sherwinzeng.mementomed.education.application.session.runtime.StudyFeedbackEventQueue;
import com.sherwinzeng.mementomed.education.application.session.runtime.StudySessionRuntime;
import com.sherwinzeng.mementomed.education.infrastructure.runtime.StudySessionRuntimeProperties;
import lombok.extern.slf4j.Slf4j;

/**
 * Bounded delayed writer that drains Redis feedback events into MySQL in persistence bursts.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Slf4j
@Component
public class StudyFeedbackPersistenceWorker {
    private final StudyFeedbackEventQueue eventQueue;
    private final StudyFeedbackBatchProcessingService processingService;
    private final StudySessionRuntime runtime;
    private final StudySessionRuntimeProperties properties;
    private final Clock clock;

    public StudyFeedbackPersistenceWorker(
            StudyFeedbackEventQueue eventQueue,
            StudyFeedbackBatchProcessingService processingService,
            StudySessionRuntime runtime,
            StudySessionRuntimeProperties properties,
            Clock clock
    ) {
        this.eventQueue = eventQueue;
        this.processingService = processingService;
        this.runtime = runtime;
        this.properties = properties;
        this.clock = clock;
    }

    @Scheduled(fixedDelayString = "${memento.medical-education.study-runtime.persistence-max-delay:5000}")
    public void persistAcceptedFeedback() {
        for (StudyFeedbackEventQueue.Event event : eventQueue.read(properties.getPersistenceBatchSize())) {
            if (!persist(event)) {
                break;
            }
        }
    }

    private boolean persist(StudyFeedbackEventQueue.Event event) {
        try {
            processingService.persist(event.acceptance());
            runtime.markPersisted(
                    event.acceptance().sessionId(),
                    event.acceptance().batchId(),
                    event.acceptedVersion(),
                    clock.instant()
            );
            eventQueue.acknowledge(event.recordId());
            eventQueue.clearRetry(event.recordId());
            return true;
        } catch (RuntimeException ex) {
            boolean permanent = ex instanceof EducationConflictException
                    || ex instanceof EducationNotFoundException
                    || ex instanceof IllegalArgumentException;
            int retryCount = eventQueue.incrementRetry(event.recordId());
            boolean exhausted = retryCount >= properties.getMaximumRetryCount();
            runtime.markFailed(
                    event.acceptance().sessionId(),
                    event.acceptance().batchId(),
                    ex.getMessage(),
                    permanent || exhausted
            );
            if (permanent || exhausted) {
                eventQueue.deadLetter(event, ex.getMessage());
                eventQueue.acknowledge(event.recordId());
                eventQueue.clearRetry(event.recordId());
            }
            log.error(
                    "{} delayed study feedback persistence failed: recordId={}, batchId={}, retryCount={}, permanent={}",
                    MementoLogContext.LOG_TITLE,
                    event.recordId(),
                    event.acceptance().batchId(),
                    retryCount,
                    permanent || exhausted,
                    ex
            );
            return permanent || exhausted;
        }
    }
}
