package com.sherwinzeng.mementomed.gateway.infrastructure.security;

import java.util.Objects;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Mono;

import com.sherwinzeng.mementomed.gateway.application.security.ActiveGatewaySessionVerifier;

/**
 * Redis-backed gateway projection for immediate access-session revocation.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Slf4j
@Repository
public class RedisActiveGatewaySessionVerifier implements ActiveGatewaySessionVerifier {
    private static final String SESSION_KEY_PREFIX = "memento-med:identity:access-session:";

    private final ReactiveStringRedisTemplate redisTemplate;

    @Autowired
    public RedisActiveGatewaySessionVerifier(ReactiveStringRedisTemplate redisTemplate) {
        this.redisTemplate = Objects.requireNonNull(redisTemplate, "redisTemplate must not be null");
    }

    /** Verifies that the active session still points to the token's device. */
    @Override
    public Mono<Boolean> isActive(String sessionId, String deviceId) {
        if (!StringUtils.hasText(sessionId) || !StringUtils.hasText(deviceId)) {
            return Mono.just(false);
        }
        return redisTemplate.opsForValue()
                .get(SESSION_KEY_PREFIX + sessionId.trim())
                .map(deviceId.trim()::equals)
                .defaultIfEmpty(false)
                .onErrorResume(exception -> {
                    log.error("Gateway session registry is unavailable.", exception);
                    return Mono.just(false);
                });
    }
}
