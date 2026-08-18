package com.sherwinzeng.mementomed.workflow.infrastructure.messaging.speech;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.Channel;
import com.sherwinzeng.mementomed.event.DomainEventEnvelope;
import com.sherwinzeng.mementomed.event.speech.SpeechAssetGeneratedPayload;
import com.sherwinzeng.mementomed.event.speech.SpeechEventTypes;
import com.sherwinzeng.mementomed.workflow.application.speech.SpeechGenerationResultApplicationService;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechConfiguration;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechContentFingerprint;
import com.sherwinzeng.mementomed.workflow.infrastructure.messaging.WorkflowReliableMessagePublisher;
import com.sherwinzeng.mementomed.workflow.infrastructure.messaging.WorkflowSpeechMessagingProperties;

class SpeechResultMessageConsumerTest {
    private static final SpeechConfiguration CONFIGURATION = new SpeechConfiguration(
            "aliyun", "cosyvoice-v3-flash", "longxiaochun_v3", "mp3", 24000);

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();
    private final SpeechGenerationResultApplicationService resultService = mock(
            SpeechGenerationResultApplicationService.class);
    private final WorkflowReliableMessagePublisher publisher = mock(WorkflowReliableMessagePublisher.class);
    private final WorkflowSpeechMessagingProperties properties = new WorkflowSpeechMessagingProperties();
    private final Channel channel = mock(Channel.class);
    private SpeechResultMessageConsumer consumer;

    @BeforeEach
    void setUp() {
        consumer = new SpeechResultMessageConsumer(objectMapper, resultService, publisher, properties);
    }

    @Test
    void acknowledgesOnlyAfterTransactionalApplicationHandling() throws Exception {
        DomainEventEnvelope<SpeechAssetGeneratedPayload> event = event("task-1");
        Message message = message(event);

        consumer.consume(message, channel);

        verify(resultService).recordGenerated(
                eq(event.eventId()),
                eq(SpeechEventTypes.ASSET_GENERATED),
                eq("trace-1"),
                any(SpeechAssetGeneratedPayload.class));
        verify(channel).basicAck(99L, false);
    }

    @Test
    void publishesTransientDatabaseFailureToTtlRetryQueueBeforeAck() throws Exception {
        DomainEventEnvelope<SpeechAssetGeneratedPayload> event = event("task-1");
        Message message = message(event);
        doThrow(new IllegalStateException("temporary database failure"))
                .when(resultService)
                .recordGenerated(anyString(), anyString(), anyString(), any(SpeechAssetGeneratedPayload.class));

        consumer.consume(message, channel);

        verify(publisher).publish(
                eq(properties.getRetryExchange()),
                eq(properties.getRetryRoutingKey()),
                eq(event.eventId()),
                anyString(),
                argThat(headers -> Integer.valueOf(1).equals(headers.get("memento-consumer-attempt"))));
        verify(channel).basicAck(99L, false);
    }

    @Test
    void deadLettersContractIdentityMismatchBeforeAck() throws Exception {
        DomainEventEnvelope<SpeechAssetGeneratedPayload> valid = event("task-1");
        DomainEventEnvelope<SpeechAssetGeneratedPayload> inconsistent = new DomainEventEnvelope<>(
                valid.eventId(),
                valid.eventType(),
                valid.eventVersion(),
                valid.aggregateType(),
                "different-task",
                valid.occurredAt(),
                valid.traceId(),
                valid.payload());
        Message message = message(inconsistent);

        consumer.consume(message, channel);

        verify(publisher).publish(
                eq(properties.getDeadLetterExchange()),
                eq(properties.getDeadLetterRoutingKey()),
                eq(valid.eventId()),
                anyString(),
                anyMap());
        verify(channel).basicAck(99L, false);
    }

    private DomainEventEnvelope<SpeechAssetGeneratedPayload> event(String taskId) {
        String contentHash = SpeechContentFingerprint.sha256("myocardial infarction", CONFIGURATION);
        return DomainEventEnvelope.create(
                SpeechEventTypes.ASSET_GENERATED,
                SpeechEventTypes.VERSION_1,
                "SpeechGenerationTask",
                taskId,
                "trace-1",
                new SpeechAssetGeneratedPayload(
                        taskId,
                        "2026.08.18",
                        6088L,
                        "myocardial infarction",
                        CONFIGURATION.provider(),
                        CONFIGURATION.model(),
                        CONFIGURATION.voice(),
                        CONFIGURATION.format(),
                        CONFIGURATION.sampleRate(),
                        contentHash,
                        "medical-vocabulary/releases/2026.08.18/asset.mp3",
                        "etag",
                        "checksum",
                        2048,
                        900,
                        "provider-request-1"));
    }

    private Message message(DomainEventEnvelope<?> event) throws Exception {
        MessageProperties messageProperties = new MessageProperties();
        messageProperties.setDeliveryTag(99L);
        messageProperties.setMessageId(event.eventId());
        return new Message(
                objectMapper.writeValueAsString(event).getBytes(StandardCharsets.UTF_8),
                messageProperties);
    }
}
