package com.sherwinzeng.mementomed.identity.infrastructure.messaging;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Getter;
import lombok.Setter;

/**
 * RabbitMQ topology, retry, and outbox scheduling settings for identity events.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "memento.identity.messaging")
public class IdentityMessagingProperties {
    private boolean enabled = true;
    private String domainExchange = "memento.domain.events";
    private String avatarRetirementQueue = "memento.identity.avatar-retirement";
    private String avatarRetirementRoutingKey = "identity.avatar.retirement-requested.v1";
    private String retryExchange = "memento.identity.retry";
    private String retryQueue = "memento.identity.avatar-retirement.retry";
    private String retryRoutingKey = "identity.avatar.retirement.retry";
    private String deadLetterExchange = "memento.identity.dead-letter";
    private String deadLetterQueue = "memento.identity.avatar-retirement.dead";
    private String deadLetterRoutingKey = "identity.avatar.retirement.dead";
    private Duration retryDelay = Duration.ofSeconds(30);
    private int consumerMaxAttempts = 4;
    private int outboxBatchSize = 50;
    private Duration publisherConfirmTimeout = Duration.ofSeconds(5);
    private Duration outboxInitialBackoff = Duration.ofSeconds(2);
    private Duration outboxMaximumBackoff = Duration.ofMinutes(5);
    private Duration outboxClaimTimeout = Duration.ofMinutes(2);
    private Duration inboxProcessingTimeout = Duration.ofMinutes(2);
    private Duration avatarPendingRecoveryTimeout = Duration.ofMinutes(2);
    private int avatarRecoveryBatchSize = 50;
}
