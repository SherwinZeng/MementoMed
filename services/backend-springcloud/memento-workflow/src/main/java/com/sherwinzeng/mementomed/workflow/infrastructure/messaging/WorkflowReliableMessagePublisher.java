package com.sherwinzeng.mementomed.workflow.infrastructure.messaging;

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
 * Publishes persistent JSON messages and requires both routing and broker confirmation.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Component
@ConditionalOnProperty(
        prefix = "memento.workflow.speech.messaging",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class WorkflowReliableMessagePublisher {
    private final RabbitTemplate rabbitTemplate;
    private final WorkflowSpeechMessagingProperties properties;

    @Autowired
    public WorkflowReliableMessagePublisher(
            RabbitTemplate rabbitTemplate,
            WorkflowSpeechMessagingProperties properties
    ) {
        this.rabbitTemplate = Objects.requireNonNull(rabbitTemplate, "rabbitTemplate must not be null");
        this.properties = Objects.requireNonNull(properties, "properties must not be null");
        this.rabbitTemplate.setMandatory(true);
    }

    public void publish(
            String exchange,
            String routingKey,
            String messageId,
            String payloadJson,
            Map<String, Object> headers
    ) {
        MessageProperties messageProperties = new MessageProperties();
        messageProperties.setContentType(MessageProperties.CONTENT_TYPE_JSON);
        messageProperties.setContentEncoding(StandardCharsets.UTF_8.name());
        messageProperties.setDeliveryMode(MessageDeliveryMode.PERSISTENT);
        messageProperties.setMessageId(messageId);
        headers.forEach(messageProperties::setHeader);
        Message message = new Message(payloadJson.getBytes(StandardCharsets.UTF_8), messageProperties);
        CorrelationData correlationData = new CorrelationData(messageId);

        try {
            rabbitTemplate.send(exchange, routingKey, message, correlationData);
            CorrelationData.Confirm confirm = correlationData.getFuture().get(
                    properties.getPublisherConfirmTimeout().toMillis(), TimeUnit.MILLISECONDS);
            if (!confirm.isAck()) {
                throw new IllegalStateException("RabbitMQ rejected message: " + confirm.getReason());
            }
            if (correlationData.getReturned() != null) {
                throw new IllegalStateException(
                        "RabbitMQ message was not routed: " + correlationData.getReturned().getReplyText());
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("RabbitMQ publication was interrupted", exception);
        } catch (Exception exception) {
            throw new IllegalStateException("RabbitMQ publication was not confirmed", exception);
        }
    }
}
