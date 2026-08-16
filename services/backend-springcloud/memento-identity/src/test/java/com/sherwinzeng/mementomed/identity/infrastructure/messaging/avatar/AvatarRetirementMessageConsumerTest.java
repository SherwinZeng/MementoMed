package com.sherwinzeng.mementomed.identity.infrastructure.messaging.avatar;

import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.Channel;
import com.sherwinzeng.mementomed.identity.application.account.IdentityAvatarLifecycleApplicationService;
import com.sherwinzeng.mementomed.identity.application.account.IdentityAvatarStorage;
import com.sherwinzeng.mementomed.identity.domain.avatar.IdentityAvatarAsset;
import com.sherwinzeng.mementomed.identity.infrastructure.messaging.IdentityMessagingProperties;
import com.sherwinzeng.mementomed.identity.infrastructure.messaging.RabbitReliableMessagePublisher;
import com.sherwinzeng.mementomed.identity.infrastructure.messaging.inbox.IdentityInboxReceipt;
import com.sherwinzeng.mementomed.identity.infrastructure.messaging.inbox.MyBatisIdentityInboxRepository;

/**
 * Unit tests for idempotent avatar retirement message handling.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class AvatarRetirementMessageConsumerTest {
    private IdentityAvatarStorage avatarStorage;
    private IdentityAvatarLifecycleApplicationService lifecycleService;
    private MyBatisIdentityInboxRepository inboxRepository;
    private RabbitReliableMessagePublisher messagePublisher;
    private IdentityMessagingProperties properties;
    private Channel channel;
    private AvatarRetirementMessageConsumer consumer;

    @BeforeEach
    void setUp() {
        avatarStorage = mock(IdentityAvatarStorage.class);
        lifecycleService = mock(IdentityAvatarLifecycleApplicationService.class);
        inboxRepository = mock(MyBatisIdentityInboxRepository.class);
        messagePublisher = mock(RabbitReliableMessagePublisher.class);
        properties = new IdentityMessagingProperties();
        channel = mock(Channel.class);
        consumer = new AvatarRetirementMessageConsumer(
                new ObjectMapper(),
                avatarStorage,
                lifecycleService,
                inboxRepository,
                messagePublisher,
                properties
        );
    }

    /**
     * Ensures a confirmed deletion updates lifecycle and Inbox before acknowledgement.
     */
    @Test
    void consumeShouldRetireAvatarAndAcknowledgeMessage() throws Exception {
        when(inboxRepository.begin("event-001", "identity.avatar.retirement-requested.v1", "asset001"))
                .thenReturn(new IdentityInboxReceipt(1, false));
        when(lifecycleService.findRetirementTarget("asset001")).thenReturn(Optional.of(retirementTarget()));
        Message message = retirementMessage();

        consumer.consume(message, channel);

        verify(avatarStorage).delete("identity/avatars/usr/asset001.png");
        verify(lifecycleService).completeRetirement("asset001", "event-001");
        verify(inboxRepository).markProcessed("event-001");
        verify(channel).basicAck(41L, false);
    }

    /**
     * Ensures an already terminal Inbox record prevents duplicate OSS operations.
     */
    @Test
    void consumeShouldAcknowledgeDuplicateWithoutDeletingAgain() throws Exception {
        when(inboxRepository.begin("event-001", "identity.avatar.retirement-requested.v1", "asset001"))
                .thenReturn(new IdentityInboxReceipt(1, true));
        Message message = retirementMessage();

        consumer.consume(message, channel);

        verify(avatarStorage, never()).delete("identity/avatars/usr/asset001.png");
        verify(channel).basicAck(41L, false);
    }

    /**
     * Ensures transient OSS failures are confirmed into the delayed retry topology.
     */
    @Test
    void consumeShouldPublishDelayedRetryBeforeAcknowledgingFailure() throws Exception {
        when(inboxRepository.begin("event-001", "identity.avatar.retirement-requested.v1", "asset001"))
                .thenReturn(new IdentityInboxReceipt(1, false));
        when(lifecycleService.findRetirementTarget("asset001")).thenReturn(Optional.of(retirementTarget()));
        org.mockito.Mockito.doThrow(new IllegalStateException("temporary OSS outage"))
                .when(avatarStorage)
                .delete("identity/avatars/usr/asset001.png");
        Message message = retirementMessage();

        consumer.consume(message, channel);

        verify(messagePublisher).publish(
                eq(properties.getRetryExchange()),
                eq(properties.getRetryRoutingKey()),
                eq("event-001"),
                eq(new String(message.getBody(), StandardCharsets.UTF_8)),
                anyMap()
        );
        verify(inboxRepository).markRetryPending(eq("event-001"), eq("IllegalStateException: temporary OSS outage"));
        verify(channel).basicAck(41L, false);
    }

    private Message retirementMessage() {
        String payload = """
                {
                  "eventId":"event-001",
                  "eventType":"identity.avatar.retirement-requested.v1",
                  "eventVersion":1,
                  "aggregateType":"IDENTITY_AVATAR_ASSET",
                  "aggregateId":"asset001",
                  "occurredAt":"2026-08-14T01:00:00Z",
                  "traceId":"trace-001",
                  "payload":{
                    "avatarAssetId":"asset001",
                    "publicUserId":"usr_avatar_001",
                    "requestedAt":"2026-08-14T01:00:00Z"
                  }
                }
                """;
        MessageProperties messageProperties = new MessageProperties();
        messageProperties.setDeliveryTag(41L);
        messageProperties.setMessageId("event-001");
        return new Message(payload.getBytes(StandardCharsets.UTF_8), messageProperties);
    }

    private IdentityAvatarAsset retirementTarget() {
        return IdentityAvatarAsset.pendingUpload(
                        "asset001",
                        17L,
                        "identity/avatars/usr/asset001.png",
                        "image/png",
                        1024,
                        Instant.parse("2026-08-14T00:00:00Z")
                )
                .activate("https://cdn.mingmingzeng.com/avatar.png", Instant.parse("2026-08-14T00:01:00Z"))
                .requestRetirement(Instant.parse("2026-08-14T01:00:00Z"));
    }
}
