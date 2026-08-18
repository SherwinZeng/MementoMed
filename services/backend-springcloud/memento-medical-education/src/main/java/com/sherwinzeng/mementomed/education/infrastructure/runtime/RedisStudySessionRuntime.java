package com.sherwinzeng.mementomed.education.infrastructure.runtime;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sherwinzeng.mementomed.education.application.common.EducationConflictException;
import com.sherwinzeng.mementomed.education.application.common.EducationNotFoundException;
import com.sherwinzeng.mementomed.education.application.session.runtime.StudySessionRuntime;
import com.sherwinzeng.mementomed.education.application.session.runtime.StudySessionRuntimeCacheMissException;
import com.sherwinzeng.mementomed.education.domain.session.StudySession;

/**
 * Redis implementation of the complete active daily study-session runtime.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Repository
public class RedisStudySessionRuntime implements StudySessionRuntime {
    private static final DefaultRedisScript<String> INITIALIZE_SCRIPT = script(
            "redis/initialize-study-session.lua"
    );
    private static final DefaultRedisScript<String> ISSUE_SCRIPT = script("redis/issue-study-cards.lua");
    private static final DefaultRedisScript<String> ACCEPT_SCRIPT = script("redis/accept-study-feedback.lua");
    private static final DefaultRedisScript<String> MARK_PERSISTED_SCRIPT = script(
            "redis/mark-study-feedback-persisted.lua"
    );

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final StudySessionRuntimeProperties properties;
    private final Clock clock;

    public RedisStudySessionRuntime(
            StringRedisTemplate redisTemplate,
            ObjectMapper objectMapper,
            StudySessionRuntimeProperties properties,
            Clock clock
    ) {
        this.redisTemplate = Objects.requireNonNull(redisTemplate, "redisTemplate must not be null");
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper must not be null");
        this.properties = Objects.requireNonNull(properties, "properties must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    @Override
    public void initialize(StudySession session) {
        Objects.requireNonNull(session, "session must not be null");
        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("sessionId", session.sessionId());
        meta.put("learnerId", session.learnerId().toString());
        meta.put("sessionVersion", session.sessionVersion());
        meta.put("totalItemCount", session.items().size());
        meta.put("completedItemCount", session.items().stream()
                .filter(item -> item.status() == com.sherwinzeng.mementomed.education.domain.session.StudySessionItem.Status.COMPLETED)
                .count());
        meta.put("status", session.status().name());
        redisTemplate.execute(
                INITIALIZE_SCRIPT,
                List.of(metaKey(session.sessionId()), freshKey(session.sessionId()), itemsKey(session.sessionId()),
                        issuedKey(session.sessionId()), repeatKey(session.sessionId())),
                json(meta),
                json(session.items().stream().map(ItemState::from).toList()),
                ttlSeconds()
        );
    }

    @Override
    public CardDelivery issueCards(Long learnerId, String sessionId, int afterPosition, int limit) {
        String raw = redisTemplate.execute(
                ISSUE_SCRIPT,
                List.of(metaKey(sessionId), freshKey(sessionId), itemsKey(sessionId), issuedKey(sessionId),
                        deliveryKey(sessionId, afterPosition, limit)),
                learnerId.toString(),
                Integer.toString(afterPosition),
                Integer.toString(limit),
                Long.toString(clock.instant().plus(properties.getDeliveryLease()).toEpochMilli()),
                ttlSeconds()
        );
        JsonNode result = jsonTree(raw);
        requireSuccessful(result, sessionId);
        List<String> itemIds = new ArrayList<>();
        result.path("itemIds").forEach(node -> itemIds.add(node.asText()));
        Map<String, ItemState> states = loadItems(sessionId, itemIds);
        List<ItemState> orderedItems = itemIds.stream().map(states::get).filter(Objects::nonNull).toList();
        return new CardDelivery(
                sessionId,
                limit,
                afterPosition,
                result.hasNonNull("nextPosition") ? result.get("nextPosition").asInt() : null,
                result.path("hasMore").asBoolean(false),
                result.path("sessionVersion").asLong(),
                result.path("persistedVersion").asLong(),
                orderedItems
        );
    }

    @Override
    public SessionSnapshot load(Long learnerId, String sessionId, List<String> itemIds) {
        List<Object> metaValues = redisTemplate.opsForHash().multiGet(
                metaKey(sessionId),
                List.of("learnerId", "sessionVersion", "persistedVersion", "answerOrdinal", "totalItemCount",
                        "completedItemCount", "status")
        );
        if (metaValues == null || metaValues.isEmpty() || metaValues.get(0) == null) {
            throw new StudySessionRuntimeCacheMissException(sessionId);
        }
        if (!learnerId.toString().equals(metaValues.get(0).toString())) {
            throw new EducationNotFoundException("Study session does not exist");
        }
        return new SessionSnapshot(
                sessionId,
                learnerId,
                longValue(metaValues, 1),
                longValue(metaValues, 2),
                intValue(metaValues, 3),
                intValue(metaValues, 4),
                intValue(metaValues, 5),
                stringValue(metaValues, 6),
                loadItems(sessionId, itemIds)
        );
    }

    @Override
    public Optional<BatchReceipt> findBatch(Long learnerId, String sessionId, String batchId) {
        Object owner = redisTemplate.opsForHash().get(metaKey(sessionId), "learnerId");
        if (owner == null) {
            return Optional.empty();
        }
        if (!learnerId.toString().equals(owner.toString())) {
            throw new EducationNotFoundException("Study session does not exist");
        }
        String raw = redisTemplate.opsForValue().get(receiptKey(sessionId, batchId));
        return raw == null ? Optional.empty() : Optional.of(receipt(sessionId, batchId, jsonTree(raw)));
    }

    @Override
    public BatchReceipt accept(FeedbackAcceptance acceptance) {
        String raw = redisTemplate.execute(
                ACCEPT_SCRIPT,
                List.of(
                        metaKey(acceptance.sessionId()),
                        itemsKey(acceptance.sessionId()),
                        repeatKey(acceptance.sessionId()),
                        issuedKey(acceptance.sessionId()),
                        receiptKey(acceptance.sessionId(), acceptance.batchId()),
                        streamKey(),
                        freshKey(acceptance.sessionId())
                ),
                acceptance.learnerId().toString(),
                acceptance.requestHash(),
                Long.toString(acceptance.baseRuntimeVersion()),
                acceptance.receivedAt().toString(),
                json(acceptance.transitions()),
                json(acceptance),
                ttlSeconds()
        );
        JsonNode result = jsonTree(raw);
        requireSuccessful(result, acceptance.sessionId());
        return receipt(acceptance.sessionId(), acceptance.batchId(), result);
    }

    @Override
    public void markPersisted(String sessionId, String batchId, long acceptedVersion, Instant persistedAt) {
        redisTemplate.execute(
                MARK_PERSISTED_SCRIPT,
                List.of(metaKey(sessionId), receiptKey(sessionId, batchId)),
                Long.toString(acceptedVersion),
                persistedAt.toString(),
                ttlSeconds()
        );
    }

    @Override
    public void markFailed(String sessionId, String batchId, String reason, boolean permanent) {
        String key = receiptKey(sessionId, batchId);
        String raw = redisTemplate.opsForValue().get(key);
        if (raw == null) {
            return;
        }
        com.fasterxml.jackson.databind.node.ObjectNode receipt = (com.fasterxml.jackson.databind.node.ObjectNode) jsonTree(raw);
        int retryCount = receipt.path("retryCount").asInt() + 1;
        receipt.put("retryCount", retryCount);
        receipt.put("failureReason", bounded(reason));
        receipt.put("status", permanent ? "DEAD_LETTER" : "RETRYING");
        redisTemplate.opsForValue().set(key, json(receipt), properties.getSessionTtl());
    }

    public String streamKey() {
        return properties.getKeyPrefix() + "feedback-stream";
    }

    private Map<String, ItemState> loadItems(String sessionId, List<String> itemIds) {
        if (itemIds.isEmpty()) {
            return Map.of();
        }
        List<Object> rawItems = redisTemplate.opsForHash().multiGet(itemsKey(sessionId), new ArrayList<>(itemIds));
        Map<String, ItemState> states = new LinkedHashMap<>();
        for (int index = 0; index < itemIds.size(); index++) {
            Object rawItem = rawItems == null ? null : rawItems.get(index);
            if (rawItem != null) {
                states.put(itemIds.get(index), read(rawItem.toString(), ItemState.class));
            }
        }
        return Map.copyOf(states);
    }

    private BatchReceipt receipt(String sessionId, String batchId, JsonNode result) {
        return new BatchReceipt(
                batchId,
                sessionId,
                result.path("status").asText(),
                result.path("attemptCount").asInt(),
                result.path("acceptedCount").asInt(),
                result.path("duplicateCount").asInt(),
                result.path("retryCount").asInt(),
                result.hasNonNull("failureReason") ? result.get("failureReason").asText() : null,
                Instant.parse(result.path("receivedAt").asText()),
                result.hasNonNull("processedAt") ? Instant.parse(result.get("processedAt").asText()) : null,
                result.path("acceptedVersion").asLong(),
                result.path("persistedVersion").asLong()
        );
    }

    private void requireSuccessful(JsonNode result, String sessionId) {
        String code = result.path("code").asText("OK");
        switch (code) {
            case "OK" -> { }
            case "CACHE_MISS" -> throw new StudySessionRuntimeCacheMissException(sessionId);
            case "NOT_FOUND", "ITEM_NOT_FOUND" -> throw new EducationNotFoundException("Study session does not exist");
            case "BATCH_CONFLICT" -> throw new EducationConflictException(
                    "batchId has already been used for different feedback content"
            );
            case "VERSION_CONFLICT", "ITEM_VERSION_CONFLICT" -> throw new EducationConflictException(
                    "Active study session changed while feedback was being accepted"
            );
            default -> throw new IllegalStateException("Unexpected study runtime result: " + code);
        }
    }

    private String sessionBase(String sessionId) {
        return properties.getKeyPrefix() + "{" + sessionId + "}:";
    }

    private String metaKey(String sessionId) { return sessionBase(sessionId) + "meta"; }
    private String freshKey(String sessionId) { return sessionBase(sessionId) + "fresh"; }
    private String itemsKey(String sessionId) { return sessionBase(sessionId) + "items"; }
    private String issuedKey(String sessionId) { return sessionBase(sessionId) + "issued"; }
    private String repeatKey(String sessionId) { return sessionBase(sessionId) + "repeat"; }
    private String deliveryKey(String sessionId, int afterPosition, int limit) {
        return sessionBase(sessionId) + "delivery:" + afterPosition + ':' + limit;
    }
    private String receiptKey(String sessionId, String batchId) { return sessionBase(sessionId) + "batch:" + batchId; }
    private String ttlSeconds() { return Long.toString(properties.getSessionTtl().toSeconds()); }

    private String json(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Unable to serialize study runtime data", ex);
        }
    }

    private JsonNode jsonTree(String value) {
        if (value == null) {
            throw new IllegalStateException("Redis study runtime returned no result");
        }
        return read(value, JsonNode.class);
    }

    private <T> T read(String value, Class<T> type) {
        try {
            return objectMapper.readValue(value, type);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Unable to deserialize study runtime data", ex);
        }
    }

    private long longValue(List<Object> values, int index) { return Long.parseLong(stringValue(values, index)); }
    private int intValue(List<Object> values, int index) { return Integer.parseInt(stringValue(values, index)); }
    private String stringValue(List<Object> values, int index) {
        Object value = values.get(index);
        return value == null ? "0" : value.toString();
    }

    private String bounded(String reason) {
        String normalized = reason == null || reason.isBlank() ? "Unknown feedback persistence failure" : reason;
        return normalized.length() <= 1000 ? normalized : normalized.substring(0, 1000);
    }

    private static DefaultRedisScript<String> script(String path) {
        DefaultRedisScript<String> script = new DefaultRedisScript<>();
        script.setLocation(new ClassPathResource(path));
        script.setResultType(String.class);
        return script;
    }
}
