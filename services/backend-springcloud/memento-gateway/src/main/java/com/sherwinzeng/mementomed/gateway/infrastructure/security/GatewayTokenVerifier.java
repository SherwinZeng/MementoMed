package com.sherwinzeng.mementomed.gateway.infrastructure.security;

/**
 * Port for verifying gateway access tokens.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface GatewayTokenVerifier {
    /**
     * Verifies one raw bearer token and returns propagation-safe user claims.
     *
     * @param token raw access token without the Bearer prefix
     * @return authenticated user claims
     */
    GatewayAuthenticatedUser verify(String token);
}
