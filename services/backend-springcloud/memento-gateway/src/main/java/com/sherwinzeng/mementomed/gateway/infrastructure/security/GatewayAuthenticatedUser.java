package com.sherwinzeng.mementomed.gateway.infrastructure.security;

/**
 * Authenticated user claims extracted from a verified Memento Med access token.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param userId internal identity user identifier
 * @param publicUserId public Memento Med user identifier
 * @param sessionId login session identifier
 * @param deviceId public identity device identifier
 * @param clientType client surface that owns the token
 * @param loginProvider provider used to create the session
 */
public record GatewayAuthenticatedUser(
        String userId,
        String publicUserId,
        String sessionId,
        String deviceId,
        String clientType,
        String loginProvider
) {
}
