package com.sherwinzeng.mementomed.workflow.infrastructure.messaging.outbox;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.sherwinzeng.mementomed.common.logging.MementoLogContext;
import com.sherwinzeng.mementomed.workflow.application.datasource.WorkflowDataSource;
import com.sherwinzeng.mementomed.workflow.application.speech.SpeechDispatchApplicationService;
import com.sherwinzeng.mementomed.workflow.infrastructure.messaging.WorkflowReliableMessagePublisher;
import com.sherwinzeng.mementomed.workflow.infrastructure.messaging.WorkflowSpeechMessagingProperties;

import lombok.extern.slf4j.Slf4j;

/**
 * Publishes committed generation requests in bounded confirmed batches.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Slf4j
@Component
@WorkflowDataSource("medicalEducation")
@ConditionalOnProperty(
        prefix = "memento.workflow.speech.messaging",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class WorkflowOutboxPublisherJob {
    private final MyBatisWorkflowOutboxRepository outboxRepository;
    private final WorkflowReliableMessagePublisher publisher;
    private final SpeechDispatchApplicationService dispatchApplicationService;
    private final WorkflowSpeechMessagingProperties properties;
    private final Clock clock;

    @Autowired
    public WorkflowOutboxPublisherJob(
            MyBatisWorkflowOutboxRepository outboxRepository,
            WorkflowReliableMessagePublisher publisher,
            SpeechDispatchApplicationService dispatchApplicationService,
            WorkflowSpeechMessagingProperties properties,
            Clock clock
    ) {
        this.outboxRepository = Objects.requireNonNull(outboxRepository, "outboxRepository must not be null");
        this.publisher = Objects.requireNonNull(publisher, "publisher must not be null");
        this.dispatchApplicationService = Objects.requireNonNull(
                dispatchApplicationService, "dispatchApplicationService must not be null");
        this.properties = Objects.requireNonNull(properties, "properties must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    @Scheduled(fixedDelayString = "${memento.workflow.speech.messaging.outbox-poll-interval:1s}")
    public void publishReadyEvents() {
        int recovered = outboxRepository.recoverStaleClaims(properties.getOutboxClaimTimeout());
        if (recovered > 0) {
            log.warn("{} workflow_outbox_stale_claims_recovered count={}",
                    MementoLogContext.LOG_TITLE, recovered);
        }

        Instant now = clock.instant();
        for (WorkflowOutboxEventEntity event
                : outboxRepository.findReady(now, properties.getOutboxBatchSize())) {
            if (outboxRepository.claim(event, now)) {
                publishClaimed(event);
            }
        }
    }

    private void publishClaimed(WorkflowOutboxEventEntity event) {
        try {
            publisher.publish(
                    properties.getDomainExchange(),
                    event.getRoutingKey(),
                    event.getEventId(),
                    event.getPayloadJson(),
                    Map.of(
                            "memento-event-type", event.getEventType(),
                            "memento-event-version", event.getEventVersion(),
                            "memento-aggregate-id", event.getAggregateId()));
            dispatchApplicationService.markDispatched(event.getAggregateId(), event.getTraceId());
            outboxRepository.markPublished(event.getId(), clock.instant());
            log.info("{} workflow_outbox_event_published traceId={} eventId={} taskId={} attempt={}",
                    MementoLogContext.LOG_TITLE,
                    MementoLogContext.valueOrUnknown(event.getTraceId()),
                    event.getEventId(),
                    event.getAggregateId(),
                    event.getAttemptCount() + 1);
        } catch (RuntimeException exception) {
            int attempt = event.getAttemptCount() + 1;
            Duration backoff = calculateBackoff(attempt);
            outboxRepository.markFailed(event.getId(), exception.getMessage(), clock.instant().plus(backoff));
            log.warn("{} workflow_outbox_publication_failed traceId={} eventId={} taskId={} "
                            + "attempt={} nextAttemptIn={}",
                    MementoLogContext.LOG_TITLE,
                    MementoLogContext.valueOrUnknown(event.getTraceId()),
                    event.getEventId(),
                    event.getAggregateId(),
                    attempt,
                    backoff,
                    exception);
        }
    }

    private Duration calculateBackoff(int attempt) {
        long multiplier = 1L << Math.min(Math.max(0, attempt - 1), 20);
        long candidateMillis;
        try {
            candidateMillis = Math.multiplyExact(properties.getOutboxInitialBackoff().toMillis(), multiplier);
        } catch (ArithmeticException exception) {
            candidateMillis = properties.getOutboxMaximumBackoff().toMillis();
        }
        return Duration.ofMillis(Math.min(candidateMillis, properties.getOutboxMaximumBackoff().toMillis()));
    }
}
