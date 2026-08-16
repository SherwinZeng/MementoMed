package com.sherwinzeng.mementomed.identity.infrastructure.messaging;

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
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Declares durable RabbitMQ topology for identity domain events and avatar retirement.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Configuration
@EnableScheduling
@ConditionalOnProperty(
        prefix = "memento.identity.messaging",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class IdentityRabbitMessagingConfiguration {
    /**
     * Declares the shared durable topic exchange for domain events.
     */
    @Bean
    public TopicExchange identityDomainEventExchange(IdentityMessagingProperties properties) {
        return new TopicExchange(properties.getDomainExchange(), true, false);
    }

    /**
     * Declares the direct exchange used to schedule consumer retries.
     */
    @Bean
    public DirectExchange identityRetryExchange(IdentityMessagingProperties properties) {
        return new DirectExchange(properties.getRetryExchange(), true, false);
    }

    /**
     * Declares the direct exchange used for terminal consumer failures.
     */
    @Bean
    public DirectExchange identityDeadLetterExchange(IdentityMessagingProperties properties) {
        return new DirectExchange(properties.getDeadLetterExchange(), true, false);
    }

    /**
     * Declares the durable quorum queue for avatar retirement work.
     */
    @Bean
    public Queue identityAvatarRetirementQueue(IdentityMessagingProperties properties) {
        return QueueBuilder.durable(properties.getAvatarRetirementQueue())
                .quorum()
                .build();
    }

    /**
     * Declares the TTL quorum queue that delays avatar retirement retries.
     */
    @Bean
    public Queue identityAvatarRetirementRetryQueue(IdentityMessagingProperties properties) {
        Map<String, Object> arguments = new HashMap<>();
        arguments.put("x-queue-type", "quorum");
        arguments.put("x-message-ttl", properties.getRetryDelay().toMillis());
        arguments.put("x-dead-letter-exchange", properties.getDomainExchange());
        arguments.put("x-dead-letter-routing-key", properties.getAvatarRetirementRoutingKey());
        return new Queue(properties.getRetryQueue(), true, false, false, arguments);
    }

    /**
     * Declares the durable quorum queue retained for manual failure recovery.
     */
    @Bean
    public Queue identityAvatarRetirementDeadQueue(IdentityMessagingProperties properties) {
        return QueueBuilder.durable(properties.getDeadLetterQueue())
                .quorum()
                .build();
    }

    /**
     * Binds avatar retirement events to their primary work queue.
     */
    @Bean
    public Binding identityAvatarRetirementBinding(
            Queue identityAvatarRetirementQueue,
            TopicExchange identityDomainEventExchange,
            IdentityMessagingProperties properties
    ) {
        return BindingBuilder.bind(identityAvatarRetirementQueue)
                .to(identityDomainEventExchange)
                .with(properties.getAvatarRetirementRoutingKey());
    }

    /**
     * Binds retry publications to the delayed retry queue.
     */
    @Bean
    public Binding identityAvatarRetirementRetryBinding(
            Queue identityAvatarRetirementRetryQueue,
            DirectExchange identityRetryExchange,
            IdentityMessagingProperties properties
    ) {
        return BindingBuilder.bind(identityAvatarRetirementRetryQueue)
                .to(identityRetryExchange)
                .with(properties.getRetryRoutingKey());
    }

    /**
     * Binds terminal failures to the dead-letter queue.
     */
    @Bean
    public Binding identityAvatarRetirementDeadBinding(
            Queue identityAvatarRetirementDeadQueue,
            DirectExchange identityDeadLetterExchange,
            IdentityMessagingProperties properties
    ) {
        return BindingBuilder.bind(identityAvatarRetirementDeadQueue)
                .to(identityDeadLetterExchange)
                .with(properties.getDeadLetterRoutingKey());
    }
}
