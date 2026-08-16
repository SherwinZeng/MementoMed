package com.sherwinzeng.mementomed.identity.infrastructure.messaging;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * RabbitMQ publisher that waits for broker confirms before reporting success.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Component
@ConditionalOnProperty(
        prefix = "memento.identity.messaging",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class RabbitReliableMessagePublisher {
    private final RabbitTemplate rabbitTemplate;
    private final IdentityMessagingProperties properties;

    @Autowired
    public RabbitReliableMessagePublisher(
            RabbitTemplate rabbitTemplate,
            IdentityMessagingProperties properties
    ) {
        this.rabbitTemplate = Objects.requireNonNull(rabbitTemplate, "rabbitTemplate must not be null");
        this.properties = Objects.requireNonNull(properties, "properties must not be null");
        this.rabbitTemplate.setMandatory(true);
    }

    /**
     * Publishes persistent JSON and waits until RabbitMQ accepts responsibility for it.
     *
     * @param exchange destination exchange
     * @param routingKey destination routing key
     * @param eventId stable message identifier
     * @param payloadJson serialized event envelope
     * @param headers additional retry or tracing headers
     */
    public void publish(
            String exchange,
            String routingKey,
            String eventId,
            String payloadJson,
            Map<String, Object> headers
    ) {
        MessageProperties messageProperties = new MessageProperties();
        messageProperties.setContentType(MessageProperties.CONTENT_TYPE_JSON);
        messageProperties.setContentEncoding(StandardCharsets.UTF_8.name());
        messageProperties.setDeliveryMode(MessageDeliveryMode.PERSISTENT);
        messageProperties.setMessageId(eventId);
        headers.forEach(messageProperties::setHeader);
        Message message = new Message(payloadJson.getBytes(StandardCharsets.UTF_8), messageProperties);
        CorrelationData correlationData = new CorrelationData(eventId);

        try {
            rabbitTemplate.send(exchange, routingKey, message, correlationData);
            CorrelationData.Confirm confirm = correlationData.getFuture().get(
                    properties.getPublisherConfirmTimeout().toMillis(),
                    TimeUnit.MILLISECONDS
            );
            if (!confirm.isAck()) {
                throw new IllegalStateException("RabbitMQ rejected event: " + confirm.getReason());
            }
            if (correlationData.getReturned() != null) {
                throw new IllegalStateException(
                        "RabbitMQ event was not routed: " + correlationData.getReturned().getReplyText()
                );
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("RabbitMQ publication was interrupted", exception);
        } catch (Exception exception) {
            throw new IllegalStateException("RabbitMQ publication was not confirmed", exception);
        }
    }
}
