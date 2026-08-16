package com.sherwinzeng.mementomed.identity.infrastructure.auth;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Objects;
import java.util.Optional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import com.sherwinzeng.mementomed.identity.application.auth.binding.IssuedSocialBindingTicket;
import com.sherwinzeng.mementomed.identity.application.auth.binding.SocialBindingChallenge;
import com.sherwinzeng.mementomed.identity.application.auth.binding.SocialBindingTicketProperties;
import com.sherwinzeng.mementomed.identity.application.auth.binding.SocialBindingTicketStore;

/**
 * Redis implementation of one-time social binding tickets.
 *
 * <p>Only a SHA-256 digest of the client-visible ticket is used in Redis keys. Provider identifiers
 * inside the stored challenge are already encrypted by the identity privacy boundary.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Repository
public class RedisSocialBindingTicketStore implements SocialBindingTicketStore {
    private static final int TICKET_RANDOM_BYTES = 32;

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final SocialBindingTicketProperties properties;
    private final SecureRandom secureRandom = new SecureRandom();

    @Autowired
    public RedisSocialBindingTicketStore(
            StringRedisTemplate redisTemplate,
            ObjectMapper objectMapper,
            SocialBindingTicketProperties properties
    ) {
        this.redisTemplate = Objects.requireNonNull(redisTemplate, "redisTemplate must not be null");
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper must not be null");
        this.properties = Objects.requireNonNull(properties, "properties must not be null");
    }

    /**
     * Issues a cryptographically random ticket and stores the protected challenge with a TTL.
     *
     * @param challenge verified social identity state
     * @param ttl ticket lifetime
     * @return client-visible opaque ticket
     */
    @Override
    public IssuedSocialBindingTicket issue(SocialBindingChallenge challenge, Duration ttl) {
        Objects.requireNonNull(challenge, "challenge must not be null");
        Objects.requireNonNull(ttl, "ttl must not be null");
        if (ttl.isZero() || ttl.isNegative()) {
            throw new IllegalArgumentException("Social binding ticket TTL must be positive");
        }
        String rawTicket = randomTicket();
        redisTemplate.opsForValue().set(redisKey(rawTicket), serialize(challenge), ttl);
        return new IssuedSocialBindingTicket(rawTicket, ttl.toSeconds());
    }

    /**
     * Reads a valid ticket without changing its one-time state.
     *
     * @param rawTicket opaque ticket supplied by the client
     * @return stored challenge when valid
     */
    @Override
    public Optional<SocialBindingChallenge> find(String rawTicket) {
        if (!StringUtils.hasText(rawTicket)) {
            return Optional.empty();
        }
        return deserialize(redisTemplate.opsForValue().get(redisKey(rawTicket)));
    }

    /**
     * Atomically removes and returns a valid one-time challenge.
     *
     * @param rawTicket opaque ticket supplied by the client
     * @return consumed challenge when valid
     */
    @Override
    public Optional<SocialBindingChallenge> consume(String rawTicket) {
        if (!StringUtils.hasText(rawTicket)) {
            return Optional.empty();
        }
        return deserialize(redisTemplate.opsForValue().getAndDelete(redisKey(rawTicket)));
    }

    private String randomTicket() {
        byte[] bytes = new byte[TICKET_RANDOM_BYTES];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String redisKey(String rawTicket) {
        return properties.getRedisKeyPrefix() + sha256(rawTicket.trim());
    }

    private String serialize(SocialBindingChallenge challenge) {
        try {
            return objectMapper.writeValueAsString(challenge);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Social binding challenge serialization failed", exception);
        }
    }

    private Optional<SocialBindingChallenge> deserialize(String serializedChallenge) {
        if (!StringUtils.hasText(serializedChallenge)) {
            return Optional.empty();
        }
        try {
            return Optional.of(objectMapper.readValue(serializedChallenge, SocialBindingChallenge.class));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Social binding challenge deserialization failed", exception);
        }
    }

    private String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 digest is unavailable", exception);
        }
    }
}
