package com.sherwinzeng.mementomed.workflow.infrastructure.messaging.speech;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.Channel;
import com.sherwinzeng.mementomed.common.logging.MementoLogContext;
import com.sherwinzeng.mementomed.event.DomainEventEnvelope;
import com.sherwinzeng.mementomed.event.speech.SpeechAssetGeneratedPayload;
import com.sherwinzeng.mementomed.event.speech.SpeechAssetGenerationFailedPayload;
import com.sherwinzeng.mementomed.event.speech.SpeechEventTypes;
import com.sherwinzeng.mementomed.workflow.application.speech.SpeechGenerationResultApplicationService;
import com.sherwinzeng.mementomed.workflow.infrastructure.messaging.WorkflowReliableMessagePublisher;
import com.sherwinzeng.mementomed.workflow.infrastructure.messaging.WorkflowSpeechMessagingProperties;

import lombok.extern.slf4j.Slf4j;

/**
 * Manually acknowledges versioned Go worker results after transactional Java persistence.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Slf4j
@Component
@ConditionalOnProperty(
        prefix = "memento.workflow.speech.messaging",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class SpeechResultMessageConsumer {
    private static final String RETRY_ATTEMPT_HEADER = "memento-consumer-attempt";

    private final ObjectMapper objectMapper;
    private final SpeechGenerationResultApplicationService resultApplicationService;
    private final WorkflowReliableMessagePublisher publisher;
    private final WorkflowSpeechMessagingProperties properties;

    public SpeechResultMessageConsumer(
            ObjectMapper objectMapper,
            SpeechGenerationResultApplicationService resultApplicationService,
            WorkflowReliableMessagePublisher publisher,
            WorkflowSpeechMessagingProperties properties
    ) {
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper must not be null");
        this.resultApplicationService = Objects.requireNonNull(
                resultApplicationService, "resultApplicationService must not be null");
        this.publisher = Objects.requireNonNull(publisher, "publisher must not be null");
        this.properties = Objects.requireNonNull(properties, "properties must not be null");
    }

    @RabbitListener(queues = "${memento.workflow.speech.messaging.result-queue:memento.workflow.speech-result}")
    public void consume(Message message, Channel channel) throws IOException {
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        try {
            DomainEventEnvelope<JsonNode> event = parse(message);
            dispatch(event);
            channel.basicAck(deliveryTag, false);
        } catch (TerminalSpeechMessageException | IllegalArgumentException exception) {
            routeTerminalFailure(message, exception, channel, deliveryTag);
        } catch (RuntimeException exception) {
            routeTransientFailure(message, exception, channel, deliveryTag);
        }
    }

    private DomainEventEnvelope<JsonNode> parse(Message message) {
        JavaType eventType = objectMapper.getTypeFactory()
                .constructParametricType(DomainEventEnvelope.class, JsonNode.class);
        try {
            return objectMapper.readValue(message.getBody(), eventType);
        } catch (IOException exception) {
            throw new TerminalSpeechMessageException("Speech result envelope is invalid JSON", exception);
        }
    }

    private void dispatch(DomainEventEnvelope<JsonNode> event) {
        if (event.eventVersion() != SpeechEventTypes.VERSION_1) {
            throw new TerminalSpeechMessageException(
                    "Unsupported speech result event version: " + event.eventVersion());
        }
        try {
            if (SpeechEventTypes.ASSET_GENERATED.equals(event.eventType())) {
                SpeechAssetGeneratedPayload payload = objectMapper.treeToValue(
                        event.payload(), SpeechAssetGeneratedPayload.class);
                validateAggregate(event, payload.taskId());
                resultApplicationService.recordGenerated(
                        event.eventId(), event.eventType(), event.traceId(), payload);
                return;
            }
            if (SpeechEventTypes.ASSET_GENERATION_FAILED.equals(event.eventType())) {
                SpeechAssetGenerationFailedPayload payload = objectMapper.treeToValue(
                        event.payload(), SpeechAssetGenerationFailedPayload.class);
                validateAggregate(event, payload.taskId());
                resultApplicationService.recordFailed(
                        event.eventId(), event.eventType(), event.traceId(), payload);
                return;
            }
        } catch (JsonProcessingException exception) {
            throw new TerminalSpeechMessageException("Speech result payload is invalid", exception);
        }
        throw new TerminalSpeechMessageException("Unsupported speech result event type: " + event.eventType());
    }

    private void validateAggregate(DomainEventEnvelope<JsonNode> event, String taskId) {
        if (!"SpeechGenerationTask".equals(event.aggregateType()) || !taskId.equals(event.aggregateId())) {
            throw new TerminalSpeechMessageException("Speech result aggregate identity is inconsistent");
        }
    }

    private void routeTransientFailure(
            Message message,
            RuntimeException exception,
            Channel channel,
            long deliveryTag
    ) throws IOException {
        int currentAttempt = readAttempt(message);
        int nextAttempt = currentAttempt + 1;
        try {
            if (nextAttempt < properties.getConsumerMaxAttempts()) {
                publisher.publish(
                        properties.getRetryExchange(),
                        properties.getRetryRoutingKey(),
                        messageId(message),
                        body(message),
                        Map.of(RETRY_ATTEMPT_HEADER, nextAttempt));
                channel.basicAck(deliveryTag, false);
                log.warn("{} speech_result_retry_scheduled messageId={} attempt={} error={}",
                        MementoLogContext.LOG_TITLE,
                        messageId(message),
                        nextAttempt,
                        exception.getMessage(),
                        exception);
                return;
            }
            publishDead(message, nextAttempt, exception.getMessage());
            channel.basicAck(deliveryTag, false);
            log.error("{} speech_result_retries_exhausted messageId={} attempts={} error={}",
                    MementoLogContext.LOG_TITLE,
                    messageId(message),
                    nextAttempt,
                    exception.getMessage(),
                    exception);
        } catch (RuntimeException publicationException) {
            channel.basicNack(deliveryTag, false, true);
            log.error("{} speech_result_retry_routing_failed messageId={} attempt={}",
                    MementoLogContext.LOG_TITLE,
                    messageId(message),
                    nextAttempt,
                    publicationException);
        }
    }

    private void routeTerminalFailure(
            Message message,
            RuntimeException exception,
            Channel channel,
            long deliveryTag
    ) throws IOException {
        try {
            publishDead(message, readAttempt(message), exception.getMessage());
            channel.basicAck(deliveryTag, false);
            log.error("{} invalid_speech_result_dead_lettered messageId={} error={}",
                    MementoLogContext.LOG_TITLE,
                    messageId(message),
                    exception.getMessage(),
                    exception);
        } catch (RuntimeException publicationException) {
            channel.basicNack(deliveryTag, false, true);
            log.error("{} invalid_speech_result_dead_letter_failed messageId={}",
                    MementoLogContext.LOG_TITLE,
                    messageId(message),
                    publicationException);
        }
    }

    private void publishDead(Message message, int attempt, String error) {
        publisher.publish(
                properties.getDeadLetterExchange(),
                properties.getDeadLetterRoutingKey(),
                messageId(message),
                body(message),
                Map.of(
                        RETRY_ATTEMPT_HEADER, attempt,
                        "memento-dead-reason", abbreviate(error)));
    }

    private int readAttempt(Message message) {
        Object value = message.getMessageProperties().getHeaders().get(RETRY_ATTEMPT_HEADER);
        return value instanceof Number number ? Math.max(0, number.intValue()) : 0;
    }

    private String messageId(Message message) {
        String messageId = message.getMessageProperties().getMessageId();
        return messageId == null || messageId.isBlank()
                ? UUID.nameUUIDFromBytes(message.getBody()).toString()
                : messageId;
    }

    private String body(Message message) {
        return new String(message.getBody(), StandardCharsets.UTF_8);
    }

    private String abbreviate(String error) {
        String normalized = error == null || error.isBlank() ? "Unknown consumer failure" : error.strip();
        return normalized.length() <= 500 ? normalized : normalized.substring(0, 500);
    }

    private static final class TerminalSpeechMessageException extends RuntimeException {
        private TerminalSpeechMessageException(String message) {
            super(message);
        }

        private TerminalSpeechMessageException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
