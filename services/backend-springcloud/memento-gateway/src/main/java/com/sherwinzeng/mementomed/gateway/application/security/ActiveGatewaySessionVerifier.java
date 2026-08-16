package com.sherwinzeng.mementomed.gateway.application.security;

import reactor.core.publisher.Mono;

/**
 * Reactive port for checking whether one device-bound access session remains active.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface ActiveGatewaySessionVerifier {
    /**
     * Checks the Redis session projection created by the identity service.
     *
     * @param sessionId access-session identifier from the verified JWT
     * @param deviceId public device identifier from the verified JWT
     * @return true only when the session exists and belongs to this device
     */
    Mono<Boolean> isActive(String sessionId, String deviceId);
}
