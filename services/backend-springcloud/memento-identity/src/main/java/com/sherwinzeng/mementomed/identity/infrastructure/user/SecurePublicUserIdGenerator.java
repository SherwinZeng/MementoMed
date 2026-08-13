package com.sherwinzeng.mementomed.identity.infrastructure.user;

import java.security.SecureRandom;
import java.util.Base64;

import org.springframework.stereotype.Component;

import com.sherwinzeng.mementomed.identity.domain.user.PublicUserIdGenerator;

/**
 * Generates non-sequential public identifiers for medical learners.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Component
public class SecurePublicUserIdGenerator implements PublicUserIdGenerator {
    private static final String PUBLIC_USER_ID_PREFIX = "usr_";
    private static final int RANDOM_BYTES = 16;

    private final SecureRandom secureRandom = new SecureRandom();

    /**
     * Generates one non-sequential public user identifier.
     *
     * @return public user identifier safe for clients and logs
     */
    @Override
    public String generate() {
        byte[] bytes = new byte[RANDOM_BYTES];
        secureRandom.nextBytes(bytes);
        return PUBLIC_USER_ID_PREFIX + Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
