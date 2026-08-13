package com.sherwinzeng.mementomed.identity.infrastructure.phone;

import java.time.Duration;
import java.util.Locale;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import com.sherwinzeng.mementomed.identity.application.auth.phone.PhoneSmsLoginProperties;
import com.sherwinzeng.mementomed.identity.application.auth.phone.PhoneVerificationCodeRepository;

/**
 * Redis-backed repository for short-lived phone SMS verification codes.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Repository
public class RedisPhoneVerificationCodeRepository implements PhoneVerificationCodeRepository {
    private final StringRedisTemplate redisTemplate;
    private final PhoneSmsLoginProperties properties;

    @Autowired
    public RedisPhoneVerificationCodeRepository(
            StringRedisTemplate redisTemplate,
            PhoneSmsLoginProperties properties
    ) {
        this.redisTemplate = Objects.requireNonNull(redisTemplate, "redisTemplate must not be null");
        this.properties = Objects.requireNonNull(properties, "properties must not be null");
    }

    /**
     * Checks whether the phone number is still inside the SMS send cooldown window.
     *
     * @param phoneNumberHash protected phone number hash
     * @return true when SMS sending should be rejected temporarily
     */
    @Override
    public boolean isSmsSendLocked(String phoneNumberHash) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(smsLockKey(phoneNumberHash)));
    }

    /**
     * Starts the SMS send cooldown window for one protected phone number.
     *
     * @param phoneNumberHash protected phone number hash
     * @param ttl cooldown lifetime
     */
    @Override
    public void lockSmsSend(String phoneNumberHash, Duration ttl) {
        redisTemplate.opsForValue().set(smsLockKey(phoneNumberHash), "1", ttl);
    }

    /**
     * Saves an SMS verification code for one protected phone number.
     *
     * @param phoneNumberHash protected phone number hash
     * @param verificationCode generated SMS verification code
     * @param ttl code lifetime
     */
    @Override
    public void saveSmsCode(String phoneNumberHash, String verificationCode, Duration ttl) {
        redisTemplate.opsForValue().set(smsCodeKey(phoneNumberHash), normalizeCode(verificationCode), ttl);
    }

    /**
     * Consumes an SMS verification code when the learner input matches.
     *
     * @param phoneNumberHash protected phone number hash
     * @param verificationCode learner-entered SMS verification code
     * @return true when the SMS code is valid
     */
    @Override
    public boolean consumeSmsCode(String phoneNumberHash, String verificationCode) {
        String key = smsCodeKey(phoneNumberHash);
        String storedValue = redisTemplate.opsForValue().get(key);
        boolean matched = normalizeCode(verificationCode).equals(storedValue);
        if (matched) {
            redisTemplate.delete(key);
        }
        return matched;
    }

    private String smsCodeKey(String phoneNumberHash) {
        return properties.getSmsCodeKeyPrefix() + phoneNumberHash.trim();
    }

    private String smsLockKey(String phoneNumberHash) {
        return properties.getSmsLockKeyPrefix() + phoneNumberHash.trim();
    }

    private String normalizeCode(String code) {
        return code == null ? "" : code.trim().toLowerCase(Locale.ROOT);
    }
}
