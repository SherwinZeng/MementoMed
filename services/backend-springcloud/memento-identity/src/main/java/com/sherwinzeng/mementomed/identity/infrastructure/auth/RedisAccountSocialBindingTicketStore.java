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

import com.sherwinzeng.mementomed.identity.application.account.binding.AccountSocialBindingChallenge;
import com.sherwinzeng.mementomed.identity.application.account.binding.AccountSocialBindingProperties;
import com.sherwinzeng.mementomed.identity.application.account.binding.AccountSocialBindingTicketStore;
import com.sherwinzeng.mementomed.identity.application.account.binding.IssuedAccountSocialBindingTicket;

/**
 * Redis implementation of authenticated account social binding tickets.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Repository
public class RedisAccountSocialBindingTicketStore implements AccountSocialBindingTicketStore {
    private static final int TICKET_RANDOM_BYTES = 32;

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final AccountSocialBindingProperties properties;
    private final SecureRandom secureRandom = new SecureRandom();

    @Autowired
    public RedisAccountSocialBindingTicketStore(
            StringRedisTemplate redisTemplate,
            ObjectMapper objectMapper,
            AccountSocialBindingProperties properties
    ) {
        this.redisTemplate = Objects.requireNonNull(redisTemplate, "redisTemplate must not be null");
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper must not be null");
        this.properties = Objects.requireNonNull(properties, "properties must not be null");
    }

    /** Issues and stores a cryptographically random one-time ticket. */
    @Override
    public IssuedAccountSocialBindingTicket issue(AccountSocialBindingChallenge challenge, Duration ttl) {
        Objects.requireNonNull(challenge, "challenge must not be null");
        Objects.requireNonNull(ttl, "ttl must not be null");
        if (ttl.isZero() || ttl.isNegative()) {
            throw new IllegalArgumentException("Account social binding ticket TTL must be positive");
        }
        String rawTicket = randomTicket();
        redisTemplate.opsForValue().set(redisKey(rawTicket), serialize(challenge), ttl);
        return new IssuedAccountSocialBindingTicket(rawTicket, ttl.toSeconds());
    }

    /** Reads an active ticket without consuming it. */
    @Override
    public Optional<AccountSocialBindingChallenge> find(String rawTicket) {
        if (!StringUtils.hasText(rawTicket)) {
            return Optional.empty();
        }
        return deserialize(redisTemplate.opsForValue().get(redisKey(rawTicket)));
    }

    /** Atomically consumes an active ticket. */
    @Override
    public Optional<AccountSocialBindingChallenge> consume(String rawTicket) {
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

    private String serialize(AccountSocialBindingChallenge challenge) {
        try {
            return objectMapper.writeValueAsString(challenge);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Account social binding challenge serialization failed", exception);
        }
    }

    private Optional<AccountSocialBindingChallenge> deserialize(String serializedChallenge) {
        if (!StringUtils.hasText(serializedChallenge)) {
            return Optional.empty();
        }
        try {
            return Optional.of(objectMapper.readValue(serializedChallenge, AccountSocialBindingChallenge.class));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Account social binding challenge deserialization failed", exception);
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
