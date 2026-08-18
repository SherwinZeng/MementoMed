package com.sherwinzeng.mementomed.gateway.infrastructure.logging;

import java.net.InetSocketAddress;
import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import com.sherwinzeng.mementomed.common.i18n.MementoLocaleHeaders;
import com.sherwinzeng.mementomed.common.logging.MementoLogContext;
import com.sherwinzeng.mementomed.gateway.infrastructure.security.GatewayTokenAuthenticationFilter;

import static org.springframework.cloud.gateway.support.ServerWebExchangeUtils.GATEWAY_ROUTE_ATTR;

/**
 * Gateway-level trace logging from request entry to response completion.
 *
 * <p>This filter owns the cross-service trace id. It logs request metadata, propagates
 * {@code X-Memento-Trace-Id} downstream, and writes the same trace id to the response. It avoids
 * logging tokens, cookies, and bodies.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Slf4j
@Component
public class GatewayTraceLoggingFilter implements GlobalFilter, Ordered {
    private static final int TRACE_FILTER_ORDER = -200;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String traceId = MementoLogContext.resolveTraceId(
                request.getHeaders().getFirst(MementoLogContext.TRACE_ID_HEADER)
        );
        long startedAtNanos = System.nanoTime();
        ServerHttpRequest tracedRequest = request.mutate()
                .headers(headers -> headers.set(MementoLogContext.TRACE_ID_HEADER, traceId))
                .build();
        ServerWebExchange tracedExchange = exchange.mutate().request(tracedRequest).build();
        tracedExchange.getResponse().getHeaders().set(MementoLogContext.TRACE_ID_HEADER, traceId);

        log.info(
                "{} gateway_trace_start traceId={} method={} uri={} query={} remote={} headers={}",
                MementoLogContext.LOG_TITLE,
                traceId,
                tracedRequest.getMethod(),
                tracedRequest.getURI().getRawPath(),
                MementoLogContext.valueOrUnknown(tracedRequest.getURI().getRawQuery()),
                remoteAddress(tracedRequest),
                requestHeaders(tracedRequest)
        );

        return chain.filter(tracedExchange)
                .doOnError(exception -> log.error(
                        "{} gateway_trace_error traceId={} method={} uri={} route={} durationMs={} exception={} message={}",
                        MementoLogContext.LOG_TITLE,
                        traceId,
                        tracedRequest.getMethod(),
                        tracedRequest.getURI().getRawPath(),
                        routeSummary(tracedExchange),
                        durationMs(startedAtNanos),
                        exception.getClass().getSimpleName(),
                        exception.getMessage(),
                        exception
                ))
                .doFinally(signalType -> log.info(
                        "{} gateway_trace_end traceId={} method={} uri={} status={} route={} durationMs={} signal={} auth={}",
                        MementoLogContext.LOG_TITLE,
                        traceId,
                        tracedRequest.getMethod(),
                        tracedRequest.getURI().getRawPath(),
                        responseStatus(tracedExchange),
                        routeSummary(tracedExchange),
                        durationMs(startedAtNanos),
                        signalType,
                        authAttributes(tracedExchange)
                ));
    }

    @Override
    public int getOrder() {
        return TRACE_FILTER_ORDER;
    }

    private Map<String, String> requestHeaders(ServerHttpRequest request) {
        HttpHeaders source = request.getHeaders();
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("host", source.getFirst(HttpHeaders.HOST));
        headers.put("accept", source.getFirst(HttpHeaders.ACCEPT));
        headers.put("acceptLanguage", source.getFirst(MementoLocaleHeaders.ACCEPT_LANGUAGE));
        headers.put("contentType", source.getFirst(HttpHeaders.CONTENT_TYPE));
        headers.put("contentLength", source.getFirst(HttpHeaders.CONTENT_LENGTH));
        headers.put("userAgent", source.getFirst(HttpHeaders.USER_AGENT));
        headers.put("referer", source.getFirst(HttpHeaders.REFERER));
        return normalize(headers);
    }

    private Map<String, String> authAttributes(ServerWebExchange exchange) {
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("userId", attribute(exchange, GatewayTokenAuthenticationFilter.ATTR_AUTH_USER_ID));
        headers.put("publicUserId", attribute(exchange, GatewayTokenAuthenticationFilter.ATTR_AUTH_PUBLIC_USER_ID));
        headers.put("sessionId", attribute(exchange, GatewayTokenAuthenticationFilter.ATTR_AUTH_SESSION_ID));
        headers.put("deviceId", attribute(exchange, GatewayTokenAuthenticationFilter.ATTR_AUTH_DEVICE_ID));
        headers.put("clientType", attribute(exchange, GatewayTokenAuthenticationFilter.ATTR_AUTH_CLIENT_TYPE));
        headers.put("loginProvider", attribute(exchange, GatewayTokenAuthenticationFilter.ATTR_AUTH_LOGIN_PROVIDER));
        return normalize(headers);
    }

    private String attribute(ServerWebExchange exchange, String key) {
        Object value = exchange.getAttribute(key);
        return value == null ? null : String.valueOf(value);
    }

    private Map<String, String> normalize(Map<String, String> headers) {
        headers.replaceAll((key, value) -> MementoLogContext.valueOrUnknown(value));
        return headers;
    }

    private String remoteAddress(ServerHttpRequest request) {
        String forwardedFor = request.getHeaders().getFirst("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        InetSocketAddress remoteAddress = request.getRemoteAddress();
        if (remoteAddress == null) {
            return MementoLogContext.UNKNOWN;
        }
        return MementoLogContext.valueOrUnknown(remoteAddress.getHostString());
    }

    private String responseStatus(ServerWebExchange exchange) {
        HttpStatusCode statusCode = exchange.getResponse().getStatusCode();
        return statusCode == null ? MementoLogContext.UNKNOWN : String.valueOf(statusCode.value());
    }

    private String routeSummary(ServerWebExchange exchange) {
        Route route = exchange.getAttribute(GATEWAY_ROUTE_ATTR);
        if (route == null) {
            return MementoLogContext.UNKNOWN;
        }
        URI uri = route.getUri();
        return route.getId() + "->" + (uri == null ? MementoLogContext.UNKNOWN : uri);
    }

    private long durationMs(long startedAtNanos) {
        return Math.max(0, (System.nanoTime() - startedAtNanos) / 1_000_000);
    }
}
