package com.sherwinzeng.mementomed.education.infrastructure.runtime;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.connection.stream.Consumer;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.connection.stream.ReadOffset;
import org.springframework.data.redis.connection.stream.RecordId;
import org.springframework.data.redis.connection.stream.StreamOffset;
import org.springframework.data.redis.connection.stream.StreamReadOptions;
import org.springframework.data.redis.connection.stream.StreamRecords;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sherwinzeng.mementomed.education.application.session.runtime.StudyFeedbackEventQueue;
import com.sherwinzeng.mementomed.education.application.session.runtime.StudySessionRuntime;

/**
 * Redis Stream consumer-group adapter for delayed MySQL persistence.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Repository
public class RedisStudyFeedbackEventQueue implements StudyFeedbackEventQueue {
    private static final String CONSUMER_GROUP = "medical-education-feedback";
    private static final String CONSUMER_NAME = "feedback-persistence-1";

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final StudySessionRuntimeProperties properties;
    private final RedisStudySessionRuntime runtime;
    private volatile boolean consumerGroupReady;

    public RedisStudyFeedbackEventQueue(
            StringRedisTemplate redisTemplate,
            ObjectMapper objectMapper,
            StudySessionRuntimeProperties properties,
            RedisStudySessionRuntime runtime
    ) {
        this.redisTemplate = Objects.requireNonNull(redisTemplate, "redisTemplate must not be null");
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper must not be null");
        this.properties = Objects.requireNonNull(properties, "properties must not be null");
        this.runtime = Objects.requireNonNull(runtime, "runtime must not be null");
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Event> read(int limit) {
        ensureConsumerGroup();
        List<MapRecord<String, Object, Object>> records = redisTemplate.opsForStream().read(
                Consumer.from(CONSUMER_GROUP, CONSUMER_NAME),
                StreamReadOptions.empty().count(limit),
                StreamOffset.create(runtime.streamKey(), ReadOffset.from("0"))
        );
        if (records == null || records.isEmpty()) {
            records = redisTemplate.opsForStream().read(
                    Consumer.from(CONSUMER_GROUP, CONSUMER_NAME),
                    StreamReadOptions.empty().count(limit),
                    StreamOffset.create(runtime.streamKey(), ReadOffset.lastConsumed())
            );
        }
        if (records == null || records.isEmpty()) {
            return List.of();
        }
        List<Event> events = new ArrayList<>(records.size());
        for (MapRecord<String, Object, Object> record : records) {
            Object payload = record.getValue().get("payload");
            if (payload == null) {
                acknowledge(record.getId().getValue());
                continue;
            }
            events.add(new Event(
                    record.getId().getValue(),
                    Long.parseLong(record.getValue().get("acceptedVersion").toString()),
                    read(payload.toString(), StudySessionRuntime.FeedbackAcceptance.class)
            ));
        }
        return List.copyOf(events);
    }

    @Override
    public void acknowledge(String recordId) {
        redisTemplate.opsForStream().acknowledge(runtime.streamKey(), CONSUMER_GROUP, RecordId.of(recordId));
    }

    @Override
    public int incrementRetry(String recordId) {
        Long value = redisTemplate.opsForHash().increment(retryKey(), recordId, 1);
        redisTemplate.expire(retryKey(), properties.getSessionTtl());
        return value == null ? 1 : value.intValue();
    }

    @Override
    public void clearRetry(String recordId) {
        redisTemplate.opsForHash().delete(retryKey(), recordId);
    }

    @Override
    public void deadLetter(Event event, String reason) {
        redisTemplate.opsForStream().add(StreamRecords.mapBacked(Map.of(
                "sourceRecordId", event.recordId(),
                "sessionId", event.acceptance().sessionId(),
                "batchId", event.acceptance().batchId(),
                "reason", reason == null ? "Unknown persistence failure" : reason,
                "payload", write(event.acceptance())
        )).withStreamKey(deadLetterKey()));
    }

    private void ensureConsumerGroup() {
        if (consumerGroupReady) {
            return;
        }
        synchronized (this) {
            if (consumerGroupReady) {
                return;
            }
            if (Boolean.FALSE.equals(redisTemplate.hasKey(runtime.streamKey()))) {
                redisTemplate.opsForStream().add(StreamRecords.mapBacked(Map.of("type", "INIT"))
                        .withStreamKey(runtime.streamKey()));
            }
            try {
                redisTemplate.opsForStream().createGroup(
                        runtime.streamKey(),
                        ReadOffset.from("0-0"),
                        CONSUMER_GROUP
                );
            } catch (DataAccessException ex) {
                if (!hasBusyGroupCause(ex)) {
                    throw ex;
                }
            }
            consumerGroupReady = true;
        }
    }

    private boolean hasBusyGroupCause(Throwable error) {
        for (Throwable current = error; current != null; current = current.getCause()) {
            if (current.getMessage() != null && current.getMessage().contains("BUSYGROUP")) {
                return true;
            }
        }
        return false;
    }

    private String retryKey() { return properties.getKeyPrefix() + "feedback-stream-retries"; }
    private String deadLetterKey() { return properties.getKeyPrefix() + "feedback-dead-letter"; }

    private String write(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Unable to serialize study feedback event", ex);
        }
    }

    private <T> T read(String value, Class<T> type) {
        try {
            return objectMapper.readValue(value, type);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Unable to deserialize study feedback event", ex);
        }
    }
}
