package com.sherwinzeng.mementomed.workflow.infrastructure.messaging;

import java.util.HashMap;
import java.util.Map;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.sherwinzeng.mementomed.event.speech.SpeechEventTypes;

/**
 * Declares quorum queues and delayed retry topology for Go worker result events.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Configuration
@ConditionalOnProperty(
        prefix = "memento.workflow.speech.messaging",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class WorkflowRabbitMessagingConfiguration {
    @Bean
    public TopicExchange workflowDomainEventExchange(WorkflowSpeechMessagingProperties properties) {
        return new TopicExchange(properties.getDomainExchange(), true, false);
    }

    @Bean
    public DirectExchange workflowSpeechRetryExchange(WorkflowSpeechMessagingProperties properties) {
        return new DirectExchange(properties.getRetryExchange(), true, false);
    }

    @Bean
    public DirectExchange workflowSpeechDeadLetterExchange(WorkflowSpeechMessagingProperties properties) {
        return new DirectExchange(properties.getDeadLetterExchange(), true, false);
    }

    @Bean
    public Queue workflowSpeechResultQueue(WorkflowSpeechMessagingProperties properties) {
        return QueueBuilder.durable(properties.getResultQueue()).quorum().build();
    }

    @Bean
    public Queue workflowSpeechResultRetryQueue(WorkflowSpeechMessagingProperties properties) {
        Map<String, Object> arguments = new HashMap<>();
        arguments.put("x-queue-type", "quorum");
        arguments.put("x-message-ttl", properties.getRetryDelay().toMillis());
        arguments.put("x-dead-letter-exchange", properties.getDomainExchange());
        arguments.put("x-dead-letter-routing-key", properties.getResultRetryRoutingKey());
        return new Queue(properties.getRetryQueue(), true, false, false, arguments);
    }

    @Bean
    public Queue workflowSpeechResultDeadQueue(WorkflowSpeechMessagingProperties properties) {
        return QueueBuilder.durable(properties.getDeadLetterQueue()).quorum().build();
    }

    @Bean
    public Binding workflowSpeechGeneratedResultBinding(
            Queue workflowSpeechResultQueue,
            TopicExchange workflowDomainEventExchange
    ) {
        return BindingBuilder.bind(workflowSpeechResultQueue)
                .to(workflowDomainEventExchange)
                .with(SpeechEventTypes.ASSET_GENERATED);
    }

    @Bean
    public Binding workflowSpeechFailedResultBinding(
            Queue workflowSpeechResultQueue,
            TopicExchange workflowDomainEventExchange
    ) {
        return BindingBuilder.bind(workflowSpeechResultQueue)
                .to(workflowDomainEventExchange)
                .with(SpeechEventTypes.ASSET_GENERATION_FAILED);
    }

    @Bean
    public Binding workflowSpeechRetriedResultBinding(
            Queue workflowSpeechResultQueue,
            TopicExchange workflowDomainEventExchange,
            WorkflowSpeechMessagingProperties properties
    ) {
        return BindingBuilder.bind(workflowSpeechResultQueue)
                .to(workflowDomainEventExchange)
                .with(properties.getResultRetryRoutingKey());
    }

    @Bean
    public Binding workflowSpeechResultRetryBinding(
            Queue workflowSpeechResultRetryQueue,
            DirectExchange workflowSpeechRetryExchange,
            WorkflowSpeechMessagingProperties properties
    ) {
        return BindingBuilder.bind(workflowSpeechResultRetryQueue)
                .to(workflowSpeechRetryExchange)
                .with(properties.getRetryRoutingKey());
    }

    @Bean
    public Binding workflowSpeechResultDeadBinding(
            Queue workflowSpeechResultDeadQueue,
            DirectExchange workflowSpeechDeadLetterExchange,
            WorkflowSpeechMessagingProperties properties
    ) {
        return BindingBuilder.bind(workflowSpeechResultDeadQueue)
                .to(workflowSpeechDeadLetterExchange)
                .with(properties.getDeadLetterRoutingKey());
    }
}
