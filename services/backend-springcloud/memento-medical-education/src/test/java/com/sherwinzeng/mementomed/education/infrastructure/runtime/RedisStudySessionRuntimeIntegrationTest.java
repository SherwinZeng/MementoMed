package com.sherwinzeng.mementomed.education.infrastructure.runtime;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.IntStream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.data.redis.connection.RedisPassword;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;

import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.sherwinzeng.mementomed.education.application.session.FeedbackAttemptCommand;
import com.sherwinzeng.mementomed.education.application.session.runtime.StudyFeedbackEventQueue;
import com.sherwinzeng.mementomed.education.application.session.runtime.StudySessionRuntime;
import com.sherwinzeng.mementomed.education.domain.session.StudySession;
import com.sherwinzeng.mementomed.education.domain.session.StudySessionItem;
import com.sherwinzeng.mementomed.education.domain.study.PracticeFeedback;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalDepartment;

/**
 * Executes the active-session Lua scripts against the project Redis container when explicitly enabled.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@EnabledIfEnvironmentVariable(named = "RUN_REDIS_INTEGRATION_TESTS", matches = "true")
class RedisStudySessionRuntimeIntegrationTest {
    private static final Instant NOW = Instant.parse("2026-08-17T06:00:00Z");
    private static final long LEARNER_ID = 2_088_821_673_071_460_353L;
    private static final long TERM_ID_BASE = 2_088_821_673_071_470_000L;

    private LettuceConnectionFactory connectionFactory;
    private StringRedisTemplate redisTemplate;
    private RedisStudySessionRuntime runtime;
    private RedisStudyFeedbackEventQueue eventQueue;
    private String keyPrefix;

    @BeforeEach
    void setUp() {
        RedisStandaloneConfiguration configuration = new RedisStandaloneConfiguration("127.0.0.1", 6379);
        configuration.setPassword(RedisPassword.of("mingmingzeng"));
        connectionFactory = new LettuceConnectionFactory(configuration);
        connectionFactory.afterPropertiesSet();
        connectionFactory.start();
        redisTemplate = new StringRedisTemplate(connectionFactory);
        redisTemplate.afterPropertiesSet();
        StudySessionRuntimeProperties properties = new StudySessionRuntimeProperties();
        keyPrefix = "memento-med:test:study-runtime:" + UUID.randomUUID() + ':';
        properties.setKeyPrefix(keyPrefix);
        JsonMapper objectMapper = JsonMapper.builder()
                        .addModule(new JavaTimeModule())
                        .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                        .build();
        runtime = new RedisStudySessionRuntime(
                redisTemplate,
                objectMapper,
                properties,
                Clock.fixed(NOW, ZoneOffset.UTC)
        );
        eventQueue = new RedisStudyFeedbackEventQueue(redisTemplate, objectMapper, properties, runtime);
    }

    @AfterEach
    void tearDown() {
        Set<String> keys = redisTemplate.keys(keyPrefix + '*');
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
        connectionFactory.destroy();
    }

    @Test
    void atomicallyIssuesCardsAcceptsFeedbackAndAdvancesPersistenceWatermark() {
        StudySession session = session();
        runtime.initialize(session);

        StudySessionRuntime.CardDelivery first = runtime.issueCards(LEARNER_ID, session.sessionId(), -1, 10);
        StudySessionRuntime.CardDelivery retry = runtime.issueCards(LEARNER_ID, session.sessionId(), -1, 10);
        StudySessionRuntime.CardDelivery second = runtime.issueCards(
                LEARNER_ID,
                session.sessionId(),
                first.nextPosition(),
                10
        );

        assertThat(first.items()).hasSize(10);
        assertThat(first.items().get(0).termId()).isEqualTo(TERM_ID_BASE);
        assertThat(retry.items()).extracting(StudySessionRuntime.ItemState::itemId)
                .containsExactlyElementsOf(first.items().stream().map(StudySessionRuntime.ItemState::itemId).toList());
        assertThat(second.items()).hasSize(2);

        StudySessionRuntime.ItemState item = first.items().get(0);
        FeedbackAttemptCommand attempt = new FeedbackAttemptCommand(
                "attempt-1",
                item.itemId(),
                1,
                PracticeFeedback.GOOD,
                Duration.ofSeconds(2),
                false
        );
        StudySessionRuntime.FeedbackAcceptance acceptance = new StudySessionRuntime.FeedbackAcceptance(
                "batch-1",
                LEARNER_ID,
                session.sessionId(),
                "request-hash",
                1,
                1,
                NOW,
                List.of(attempt),
                List.of(new StudySessionRuntime.Transition(
                        attempt.attemptId(),
                        attempt.itemId(),
                        0,
                        1,
                        1,
                        4,
                        25,
                        StudySessionItem.Status.LEARNING,
                        PracticeFeedback.GOOD,
                        PracticeFeedback.GOOD,
                        2000,
                        false,
                        NOW,
                        null,
                        true,
                        false
                ))
        );

        StudySessionRuntime.BatchReceipt accepted = runtime.accept(acceptance);
        StudySessionRuntime.BatchReceipt duplicate = runtime.accept(acceptance);
        List<StudyFeedbackEventQueue.Event> events = eventQueue.read(10);
        runtime.markPersisted(session.sessionId(), acceptance.batchId(), accepted.acceptedVersion(), NOW.plusSeconds(5));
        StudySessionRuntime.BatchReceipt persisted = runtime.findBatch(
                LEARNER_ID,
                session.sessionId(),
                "batch-1"
        ).orElseThrow();

        assertThat(accepted.status()).isEqualTo("SERVER_ACCEPTED");
        assertThat(duplicate).isEqualTo(accepted);
        assertThat(events).singleElement().satisfies(event -> {
            assertThat(event.acceptedVersion()).isEqualTo(accepted.acceptedVersion());
            assertThat(event.acceptance().batchId()).isEqualTo(acceptance.batchId());
            assertThat(event.acceptance().learnerId()).isEqualTo(LEARNER_ID);
        });
        eventQueue.acknowledge(events.get(0).recordId());
        assertThat(eventQueue.read(10)).isEmpty();
        assertThat(redisTemplate.opsForStream().size(runtime.streamKey())).isEqualTo(1);
        assertThat(persisted.status()).isEqualTo("PERSISTED");
        assertThat(persisted.persistedVersion()).isEqualTo(accepted.acceptedVersion());
    }

    private StudySession session() {
        String sessionId = "session-redis-test";
        List<StudySessionItem> items = IntStream.range(0, 12)
                .mapToObj(position -> StudySessionItem.pending(
                        sessionId,
                        position,
                        TERM_ID_BASE + position,
                        MedicalDepartment.CARDIOVASCULAR_MEDICINE,
                        StudySessionItem.Source.NEW
                ))
                .toList();
        return StudySession.create(
                sessionId,
                LEARNER_ID,
                LocalDate.of(2026, 8, 17),
                1,
                1,
                12,
                0,
                items,
                NOW
        );
    }
}
