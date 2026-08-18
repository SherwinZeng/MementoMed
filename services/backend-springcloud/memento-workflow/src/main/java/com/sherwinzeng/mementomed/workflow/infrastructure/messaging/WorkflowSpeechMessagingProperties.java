package com.sherwinzeng.mementomed.workflow.infrastructure.messaging;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Getter;
import lombok.Setter;

/**
 * Reliable RabbitMQ topology and retry settings for the speech workflow.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "memento.workflow.speech.messaging")
public class WorkflowSpeechMessagingProperties {
    private boolean enabled = true;
    private String domainExchange = "memento.domain.events";
    private String resultQueue = "memento.workflow.speech-result";
    private String resultRetryRoutingKey = "workflow.speech.result.retry";
    private String retryExchange = "memento.workflow.retry";
    private String retryQueue = "memento.workflow.speech-result.retry";
    private String retryRoutingKey = "workflow.speech.result.retry.publish";
    private String deadLetterExchange = "memento.workflow.dead-letter";
    private String deadLetterQueue = "memento.workflow.speech-result.dead";
    private String deadLetterRoutingKey = "workflow.speech.result.dead";
    private Duration retryDelay = Duration.ofSeconds(30);
    private int consumerMaxAttempts = 5;
    private int outboxBatchSize = 200;
    private Duration publisherConfirmTimeout = Duration.ofSeconds(5);
    private Duration outboxInitialBackoff = Duration.ofSeconds(2);
    private Duration outboxMaximumBackoff = Duration.ofMinutes(5);
    private Duration outboxClaimTimeout = Duration.ofMinutes(2);
}
