package com.sherwinzeng.mementomed.identity.infrastructure.auth;

import java.time.Duration;
import java.util.Objects;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import com.sherwinzeng.mementomed.identity.application.auth.session.ActiveAccessSessionRegistry;

/**
 * Redis projection of active access-token sessions for gateway revocation checks.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Repository
public class RedisActiveAccessSessionRegistry implements ActiveAccessSessionRegistry {
    public static final String SESSION_KEY_PREFIX = "memento-med:identity:access-session:";
    private static final String DEVICE_INDEX_PREFIX = "memento-med:identity:device-sessions:";

    private final StringRedisTemplate redisTemplate;

    @Autowired
    public RedisActiveAccessSessionRegistry(StringRedisTemplate redisTemplate) {
        this.redisTemplate = Objects.requireNonNull(redisTemplate, "redisTemplate must not be null");
    }

    @Override
    public void activate(String sessionId, String deviceId, Duration accessTokenTtl, Duration deviceIndexTtl) {
        Objects.requireNonNull(accessTokenTtl, "accessTokenTtl must not be null");
        Objects.requireNonNull(deviceIndexTtl, "deviceIndexTtl must not be null");
        redisTemplate.opsForValue().set(sessionKey(sessionId), deviceId, accessTokenTtl);
        String deviceIndexKey = deviceIndexKey(deviceId);
        redisTemplate.opsForSet().add(deviceIndexKey, sessionId);
        redisTemplate.expire(deviceIndexKey, deviceIndexTtl);
    }

    @Override
    public void revokeSession(String sessionId) {
        redisTemplate.delete(sessionKey(sessionId));
    }

    @Override
    public void revokeDevice(String deviceId) {
        String indexKey = deviceIndexKey(deviceId);
        Set<String> sessionIds = redisTemplate.opsForSet().members(indexKey);
        if (sessionIds != null && !sessionIds.isEmpty()) {
            redisTemplate.delete(sessionIds.stream().map(this::sessionKey).toList());
        }
        redisTemplate.delete(indexKey);
    }

    private String sessionKey(String sessionId) {
        return SESSION_KEY_PREFIX + requireText(sessionId, "sessionId");
    }

    private String deviceIndexKey(String deviceId) {
        return DEVICE_INDEX_PREFIX + requireText(deviceId, "deviceId");
    }

    private String requireText(String value, String name) {
        Objects.requireNonNull(value, name + " must not be null");
        String normalized = value.trim();
        if (normalized.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return normalized;
    }
}
