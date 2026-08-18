package com.sherwinzeng.mementomed.gateway.infrastructure.logging;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import com.sherwinzeng.mementomed.common.logging.MementoLogContext;
import com.sherwinzeng.mementomed.gateway.infrastructure.security.GatewayTokenAuthenticationFilter;

/**
 * Unit tests for gateway trace id propagation and request lifecycle logging.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class GatewayTraceLoggingFilterTest {
    @Test
    void filterShouldCreateTraceIdAndPropagateItDownstream() {
        GatewayTraceLoggingFilter filter = new GatewayTraceLoggingFilter();
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest
                .get("/api/v1/medical-education/vocabulary/terms/page")
                .queryParam("departmentCode", "cardiovascular_medicine")
                .header("User-Agent", "MementoMedTest/1.0")
                .build());
        AtomicReference<ServerWebExchange> forwardedExchange = new AtomicReference<>();

        StepVerifier.create(filter.filter(exchange, captureChain(forwardedExchange)))
                .verifyComplete();

        String traceId = forwardedExchange.get().getRequest().getHeaders()
                .getFirst(MementoLogContext.TRACE_ID_HEADER);
        assertThat(traceId).isNotBlank();
        assertThat(exchange.getResponse().getHeaders().getFirst(MementoLogContext.TRACE_ID_HEADER))
                .isEqualTo(traceId);
        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void filterShouldReuseIncomingTraceId() {
        GatewayTraceLoggingFilter filter = new GatewayTraceLoggingFilter();
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest
                .post("/api/v1/identity/auth/phone/login")
                .header(MementoLogContext.TRACE_ID_HEADER, "trace-from-client")
                .build());
        AtomicReference<ServerWebExchange> forwardedExchange = new AtomicReference<>();

        StepVerifier.create(filter.filter(exchange, captureChain(forwardedExchange)))
                .verifyComplete();

        assertThat(forwardedExchange.get().getRequest().getHeaders()
                .getFirst(MementoLogContext.TRACE_ID_HEADER)).isEqualTo("trace-from-client");
        assertThat(exchange.getResponse().getHeaders().getFirst(MementoLogContext.TRACE_ID_HEADER))
                .isEqualTo("trace-from-client");
    }

    @Test
    void filterShouldRunBeforeAuthentication() {
        GatewayTraceLoggingFilter filter = new GatewayTraceLoggingFilter();
        GatewayTokenAuthenticationFilter authenticationFilter = new GatewayTokenAuthenticationFilter(
                new com.sherwinzeng.mementomed.gateway.infrastructure.security.GatewayAuthProperties(),
                token -> {
                    throw new AssertionError("Token verification is not used by this order test.");
                },
                (sessionId, deviceId) -> {
                    throw new AssertionError("Session verification is not used by this order test.");
                }
        );

        assertThat(filter.getOrder()).isLessThan(authenticationFilter.getOrder());
    }

    private GatewayFilterChain captureChain(AtomicReference<ServerWebExchange> forwardedExchange) {
        return exchange -> {
            forwardedExchange.set(exchange);
            exchange.getResponse().setStatusCode(HttpStatus.OK);
            return Mono.empty();
        };
    }
}
