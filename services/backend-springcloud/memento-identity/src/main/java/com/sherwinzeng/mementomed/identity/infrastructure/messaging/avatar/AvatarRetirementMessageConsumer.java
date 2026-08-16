package com.sherwinzeng.mementomed.identity.infrastructure.messaging.avatar;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Objects;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.Channel;
import com.sherwinzeng.mementomed.identity.application.account.IdentityAvatarLifecycleApplicationService;
import com.sherwinzeng.mementomed.identity.application.account.IdentityAvatarStorage;
import com.sherwinzeng.mementomed.identity.application.account.event.IdentityAvatarEventTypes;
import com.sherwinzeng.mementomed.identity.domain.avatar.IdentityAvatarAsset;
import com.sherwinzeng.mementomed.identity.infrastructure.messaging.IdentityMessagingProperties;
import com.sherwinzeng.mementomed.identity.infrastructure.messaging.RabbitReliableMessagePublisher;
import com.sherwinzeng.mementomed.identity.infrastructure.messaging.inbox.IdentityInboxReceipt;
import com.sherwinzeng.mementomed.identity.infrastructure.messaging.inbox.MyBatisIdentityInboxRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * Idempotent RabbitMQ consumer that retires superseded or failed identity avatar objects.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Slf4j
@Component
@ConditionalOnProperty(
        prefix = "memento.identity.messaging",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class AvatarRetirementMessageConsumer {
    private final ObjectMapper objectMapper;
    private final IdentityAvatarStorage avatarStorage;
    private final IdentityAvatarLifecycleApplicationService avatarLifecycleApplicationService;
    private final MyBatisIdentityInboxRepository inboxRepository;
    private final RabbitReliableMessagePublisher messagePublisher;
    private final IdentityMessagingProperties properties;

    @Autowired
    public AvatarRetirementMessageConsumer(
            ObjectMapper objectMapper,
            IdentityAvatarStorage avatarStorage,
            IdentityAvatarLifecycleApplicationService avatarLifecycleApplicationService,
            MyBatisIdentityInboxRepository inboxRepository,
            RabbitReliableMessagePublisher messagePublisher,
            IdentityMessagingProperties properties
    ) {
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper must not be null");
        this.avatarStorage = Objects.requireNonNull(avatarStorage, "avatarStorage must not be null");
        this.avatarLifecycleApplicationService = Objects.requireNonNull(
                avatarLifecycleApplicationService,
                "avatarLifecycleApplicationService must not be null"
        );
        this.inboxRepository = Objects.requireNonNull(inboxRepository, "inboxRepository must not be null");
        this.messagePublisher = Objects.requireNonNull(messagePublisher, "messagePublisher must not be null");
        this.properties = Objects.requireNonNull(properties, "properties must not be null");
    }

    /**
     * Deletes one retired avatar with durable retries and dead-letter fallback.
     *
     * @param message RabbitMQ event message
     * @param channel AMQP channel used for explicit acknowledgement
     * @throws Exception when broker acknowledgement fails
     */
    @RabbitListener(
            queues = "${memento.identity.messaging.avatar-retirement-queue:memento.identity.avatar-retirement}",
            ackMode = "MANUAL",
            concurrency = "1"
    )
    public void consume(Message message, Channel channel) throws Exception {
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        String payloadJson = new String(message.getBody(), StandardCharsets.UTF_8);
        ParsedAvatarRetirementEvent event;
        try {
            event = parse(payloadJson);
        } catch (RuntimeException exception) {
            routeInvalidMessageToDeadLetter(message, payloadJson, exception);
            channel.basicAck(deliveryTag, false);
            return;
        }

        IdentityInboxReceipt receipt = inboxRepository.begin(event.eventId(), event.eventType(), event.aggregateId());
        if (receipt.terminal()) {
            channel.basicAck(deliveryTag, false);
            return;
        }

        try {
            IdentityAvatarAsset retirementTarget = avatarLifecycleApplicationService
                    .findRetirementTarget(event.avatarAssetId())
                    .orElse(null);
            if (retirementTarget != null) {
                avatarStorage.delete(retirementTarget.objectKey());
                avatarLifecycleApplicationService.completeRetirement(event.avatarAssetId(), event.eventId());
            }
            inboxRepository.markProcessed(event.eventId());
            channel.basicAck(deliveryTag, false);
        } catch (RuntimeException exception) {
            handleFailure(message, channel, payloadJson, event, receipt.attemptCount(), exception);
        }
    }

    private void handleFailure(
            Message originalMessage,
            Channel channel,
            String payloadJson,
            ParsedAvatarRetirementEvent event,
            int attempt,
            RuntimeException exception
    ) throws Exception {
        String reason = failureReason(exception);
        try {
            if (attempt < properties.getConsumerMaxAttempts()) {
                messagePublisher.publish(
                        properties.getRetryExchange(),
                        properties.getRetryRoutingKey(),
                        event.eventId(),
                        payloadJson,
                        Map.of("memento-retry-attempt", attempt)
                );
                inboxRepository.markRetryPending(event.eventId(), reason);
                channel.basicAck(originalMessage.getMessageProperties().getDeliveryTag(), false);
                log.warn(
                        "Identity avatar retirement scheduled for retry, eventId={}, attempt={}",
                        event.eventId(),
                        attempt,
                        exception
                );
                return;
            }

            messagePublisher.publish(
                    properties.getDeadLetterExchange(),
                    properties.getDeadLetterRoutingKey(),
                    event.eventId(),
                    payloadJson,
                    Map.of("memento-dead-letter-reason", reason)
            );
            avatarLifecycleApplicationService.markRetirementFailed(
                    event.avatarAssetId(),
                    event.eventId(),
                    reason
            );
            inboxRepository.markDead(event.eventId(), reason);
            channel.basicAck(originalMessage.getMessageProperties().getDeliveryTag(), false);
            log.error(
                    "Identity avatar retirement exhausted retries, eventId={}, attempts={}",
                    event.eventId(),
                    attempt,
                    exception
            );
        } catch (RuntimeException publicationFailure) {
            channel.basicNack(originalMessage.getMessageProperties().getDeliveryTag(), false, true);
            log.error("Avatar retirement retry routing failed, eventId={}", event.eventId(), publicationFailure);
        }
    }

    private void routeInvalidMessageToDeadLetter(
            Message originalMessage,
            String payloadJson,
            RuntimeException exception
    ) {
        String messageId = originalMessage.getMessageProperties().getMessageId();
        String safeMessageId = messageId == null || messageId.isBlank()
                ? "invalid-avatar-retirement-message"
                : messageId;
        messagePublisher.publish(
                properties.getDeadLetterExchange(),
                properties.getDeadLetterRoutingKey(),
                safeMessageId,
                payloadJson,
                Map.of("memento-dead-letter-reason", failureReason(exception))
        );
        log.error("Invalid identity avatar retirement event moved to dead letter", exception);
    }

    private ParsedAvatarRetirementEvent parse(String payloadJson) {
        try {
            JsonNode root = objectMapper.readTree(payloadJson);
            String eventId = requiredText(root, "eventId");
            String eventType = requiredText(root, "eventType");
            if (!IdentityAvatarEventTypes.RETIREMENT_REQUESTED.equals(eventType)) {
                throw new IllegalArgumentException("Unsupported identity avatar event type: " + eventType);
            }
            String aggregateId = requiredText(root, "aggregateId");
            JsonNode payload = root.path("payload");
            String avatarAssetId = requiredText(payload, "avatarAssetId");
            if (!aggregateId.equals(avatarAssetId)) {
                throw new IllegalArgumentException("Avatar event aggregate does not match its payload");
            }
            return new ParsedAvatarRetirementEvent(eventId, eventType, aggregateId, avatarAssetId);
        } catch (Exception exception) {
            throw new IllegalArgumentException("Identity avatar retirement event is invalid", exception);
        }
    }

    private String requiredText(JsonNode node, String fieldName) {
        JsonNode value = node.path(fieldName);
        if (!value.isTextual() || value.textValue().isBlank()) {
            throw new IllegalArgumentException("Required event field is invalid: " + fieldName);
        }
        return value.textValue().trim();
    }

    private String failureReason(RuntimeException exception) {
        String message = exception.getMessage();
        String reason = message == null || message.isBlank()
                ? exception.getClass().getSimpleName()
                : exception.getClass().getSimpleName() + ": " + message;
        return reason.length() <= 500 ? reason : reason.substring(0, 500);
    }

    private record ParsedAvatarRetirementEvent(
            String eventId,
            String eventType,
            String aggregateId,
            String avatarAssetId
    ) {
    }
}
