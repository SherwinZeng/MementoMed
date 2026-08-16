package com.sherwinzeng.mementomed.identity.application.auth.session;

import java.time.Duration;

/**
 * Fast session registry used by the gateway for immediate device revocation.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface ActiveAccessSessionRegistry {
    void activate(String sessionId, String deviceId, Duration accessTokenTtl, Duration deviceIndexTtl);

    void revokeSession(String sessionId);

    void revokeDevice(String deviceId);
}
