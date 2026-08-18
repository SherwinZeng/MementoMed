package com.sherwinzeng.mementomed.gateway.infrastructure.security;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import com.sherwinzeng.mementomed.common.auth.MementoAuthHeaders;
import com.sherwinzeng.mementomed.common.i18n.MementoLocaleHeaders;
import com.sherwinzeng.mementomed.gateway.application.security.ActiveGatewaySessionVerifier;

/**
 * Gateway filter that validates Memento Med access tokens and propagates trusted user headers.
 *
 * <p>Downstream services must trust user identity only from these gateway-owned headers. Any
 * client-supplied Memento authentication headers are removed before routing.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Slf4j
@Component
public class GatewayTokenAuthenticationFilter implements GlobalFilter, Ordered {
    private static final String BEARER_PREFIX = "Bearer ";
    private static final int AUTH_FILTER_ORDER = -100;
    public static final String ATTR_AUTH_USER_ID = "memento.gateway.auth.userId";
    public static final String ATTR_AUTH_PUBLIC_USER_ID = "memento.gateway.auth.publicUserId";
    public static final String ATTR_AUTH_SESSION_ID = "memento.gateway.auth.sessionId";
    public static final String ATTR_AUTH_DEVICE_ID = "memento.gateway.auth.deviceId";
    public static final String ATTR_AUTH_CLIENT_TYPE = "memento.gateway.auth.clientType";
    public static final String ATTR_AUTH_LOGIN_PROVIDER = "memento.gateway.auth.loginProvider";

    private static final List<String> AUTH_HEADERS = List.of(
            MementoAuthHeaders.USER_ID,
            MementoAuthHeaders.PUBLIC_USER_ID,
            MementoAuthHeaders.SESSION_ID,
            MementoAuthHeaders.DEVICE_ID,
            MementoAuthHeaders.CLIENT_TYPE,
            MementoAuthHeaders.LOGIN_PROVIDER
    );

    private final GatewayAuthProperties properties;
    private final GatewayTokenVerifier tokenVerifier;
    private final ActiveGatewaySessionVerifier activeSessionVerifier;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    /**
     * Creates the gateway token authentication filter.
     *
     * @param properties gateway authentication properties
     * @param tokenVerifier access token verifier
     * @param activeSessionVerifier active session projection verifier
     */
    @Autowired
    public GatewayTokenAuthenticationFilter(
            GatewayAuthProperties properties,
            GatewayTokenVerifier tokenVerifier,
            ActiveGatewaySessionVerifier activeSessionVerifier
    ) {
        this.properties = Objects.requireNonNull(properties, "properties must not be null");
        this.tokenVerifier = Objects.requireNonNull(tokenVerifier, "tokenVerifier must not be null");
        this.activeSessionVerifier = Objects.requireNonNull(
                activeSessionVerifier,
                "activeSessionVerifier must not be null"
        );
    }

    /**
     * Authenticates protected gateway requests and forwards trusted user headers.
     *
     * @param exchange current gateway exchange
     * @param chain gateway filter chain
     * @return completion signal
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest forwardingRequest = prepareForwardingHeaders(exchange.getRequest());
        ServerWebExchange forwardingExchange = exchange.mutate().request(forwardingRequest).build();

        if (!properties.isEnabled()
                || HttpMethod.OPTIONS.equals(forwardingRequest.getMethod())
                || isAdminTokenGatewayAuthorized(forwardingExchange)
                || isPermitPath(forwardingRequest)) {
            return chain.filter(forwardingExchange);
        }

        try {
            String bearerToken = resolveBearerToken(forwardingRequest.getHeaders().getFirst(HttpHeaders.AUTHORIZATION));
            GatewayAuthenticatedUser authenticatedUser = tokenVerifier.verify(bearerToken);
            return activeSessionVerifier.isActive(
                    authenticatedUser.sessionId(),
                    authenticatedUser.deviceId()
            ).flatMap(active -> {
                if (!active) {
                    return unauthorized(
                            forwardingExchange,
                            "SESSION_REVOKED",
                            "This login session has ended. Sign in again."
                    );
                }
                applyAuthenticatedAttributes(forwardingExchange, authenticatedUser);
                ServerHttpRequest authenticatedRequest = forwardingRequest.mutate()
                        .headers(headers -> applyAuthenticatedHeaders(headers, authenticatedUser))
                        .build();
                return chain.filter(forwardingExchange.mutate().request(authenticatedRequest).build());
            });
        } catch (GatewayAuthenticationException ex) {
            log.debug("Gateway rejected unauthenticated request. path={}, code={}",
                    forwardingRequest.getPath().pathWithinApplication().value(), ex.code());
            return unauthorized(forwardingExchange, ex.code(), ex.getMessage());
        }
    }

    /**
     * Gives authentication a high priority before gateway route filters.
     *
     * @return filter order
     */
    @Override
    public int getOrder() {
        return AUTH_FILTER_ORDER;
    }

    private boolean isPermitPath(ServerHttpRequest request) {
        String path = request.getPath().pathWithinApplication().value();
        return properties.getPermitPaths()
                .stream()
                .filter(StringUtils::hasText)
                .anyMatch(pattern -> pathMatcher.match(pattern.trim(), path));
    }

    private boolean isAdminTokenGatewayAuthorized(ServerWebExchange exchange) {
        return Boolean.TRUE.equals(exchange.getAttribute(
                AdminTokenAccessFilter.ATTR_ADMIN_TOKEN_GATEWAY_AUTHORIZED
        ));
    }

    private ServerHttpRequest prepareForwardingHeaders(ServerHttpRequest request) {
        return request.mutate()
                .headers(headers -> {
                    AUTH_HEADERS.forEach(headers::remove);
                    propagateLocaleHeader(headers);
                })
                .build();
    }

    private void propagateLocaleHeader(HttpHeaders headers) {
        String acceptLanguage = headers.getFirst(MementoLocaleHeaders.ACCEPT_LANGUAGE);
        if (StringUtils.hasText(acceptLanguage)) {
            headers.set(MementoLocaleHeaders.ACCEPT_LANGUAGE, acceptLanguage.trim());
        }
    }

    private String resolveBearerToken(String authorizationHeader) {
        if (!StringUtils.hasText(authorizationHeader)
                || !authorizationHeader.regionMatches(true, 0, BEARER_PREFIX, 0, BEARER_PREFIX.length())) {
            throw new GatewayAuthenticationException("TOKEN_MISSING", "Authorization token is required.");
        }
        String token = authorizationHeader.substring(BEARER_PREFIX.length()).trim();
        if (!StringUtils.hasText(token)) {
            throw new GatewayAuthenticationException("TOKEN_MISSING", "Authorization token is required.");
        }
        return token;
    }

    private void applyAuthenticatedHeaders(HttpHeaders headers, GatewayAuthenticatedUser authenticatedUser) {
        headers.set(MementoAuthHeaders.USER_ID, authenticatedUser.userId());
        headers.set(MementoAuthHeaders.PUBLIC_USER_ID, authenticatedUser.publicUserId());
        headers.set(MementoAuthHeaders.SESSION_ID, authenticatedUser.sessionId());
        headers.set(MementoAuthHeaders.DEVICE_ID, authenticatedUser.deviceId());
        headers.set(MementoAuthHeaders.CLIENT_TYPE, authenticatedUser.clientType());
        headers.set(MementoAuthHeaders.LOGIN_PROVIDER, authenticatedUser.loginProvider());
    }

    private void applyAuthenticatedAttributes(
            ServerWebExchange exchange,
            GatewayAuthenticatedUser authenticatedUser
    ) {
        exchange.getAttributes().put(ATTR_AUTH_USER_ID, authenticatedUser.userId());
        exchange.getAttributes().put(ATTR_AUTH_PUBLIC_USER_ID, authenticatedUser.publicUserId());
        exchange.getAttributes().put(ATTR_AUTH_SESSION_ID, authenticatedUser.sessionId());
        exchange.getAttributes().put(ATTR_AUTH_DEVICE_ID, authenticatedUser.deviceId());
        exchange.getAttributes().put(ATTR_AUTH_CLIENT_TYPE, authenticatedUser.clientType());
        exchange.getAttributes().put(ATTR_AUTH_LOGIN_PROVIDER, authenticatedUser.loginProvider());
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String code, String message) {
        byte[] body = jsonBody(code, message).getBytes(StandardCharsets.UTF_8);
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        return exchange.getResponse().writeWith(Mono.just(exchange.getResponse().bufferFactory().wrap(body)));
    }

    private String jsonBody(String code, String message) {
        return """
                {"code":"%s","message":"%s","data":null,"timestamp":"%s"}
                """.formatted(escapeJson(code), escapeJson(message), java.time.Instant.now()).trim();
    }

    private String escapeJson(String value) {
        return String.valueOf(value)
                .replace("\\", "\\\\")
                .replace("\"", "\\\"");
    }
}
