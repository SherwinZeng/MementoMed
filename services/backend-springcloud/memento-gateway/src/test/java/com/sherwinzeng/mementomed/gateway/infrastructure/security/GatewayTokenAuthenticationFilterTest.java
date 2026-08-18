package com.sherwinzeng.mementomed.gateway.infrastructure.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import com.sherwinzeng.mementomed.common.auth.MementoAuthHeaders;
import com.sherwinzeng.mementomed.common.i18n.MementoLocaleHeaders;

/**
 * Unit tests for gateway token authentication and trusted header propagation.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class GatewayTokenAuthenticationFilterTest {
    /**
     * Ensures public login endpoints pass through without token verification.
     */
    @Test
    void filterShouldPermitConfiguredPublicPath() {
        GatewayAuthProperties properties = properties();
        GatewayTokenAuthenticationFilter filter = new GatewayTokenAuthenticationFilter(
                properties,
                token -> {
                    throw new AssertionError("Public paths must not verify tokens.");
                },
                (sessionId, deviceId) -> {
                    throw new AssertionError("Public paths must not verify active sessions.");
                }
        );
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest
                .post("/api/v1/identity/auth/phone/login")
                .header(MementoLocaleHeaders.ACCEPT_LANGUAGE, "zh-CN ")
                .build());
        AtomicReference<ServerWebExchange> forwardedExchange = new AtomicReference<>();

        StepVerifier.create(filter.filter(exchange, captureChain(forwardedExchange)))
                .verifyComplete();

        assertThat(forwardedExchange.get()).isNotNull();
        assertThat(forwardedExchange.get().getRequest().getHeaders()
                .getFirst(MementoLocaleHeaders.ACCEPT_LANGUAGE)).isEqualTo("zh-CN");
    }

    /**
     * Ensures the dedicated administration boundary can authorize token issuance without a bearer token.
     */
    @Test
    void filterShouldPermitGatewayAuthorizedAdminTokenRequest() {
        GatewayTokenAuthenticationFilter filter = new GatewayTokenAuthenticationFilter(
                properties(),
                token -> {
                    throw new AssertionError("Gateway-authorized token issuance must not verify bearer tokens.");
                },
                (sessionId, deviceId) -> {
                    throw new AssertionError("Gateway-authorized token issuance must not verify active sessions.");
                }
        );
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest
                .post("/api/v1/identity/auth/admin/dev-login")
                .build());
        exchange.getAttributes().put(
                AdminTokenAccessFilter.ATTR_ADMIN_TOKEN_GATEWAY_AUTHORIZED,
                Boolean.TRUE
        );
        AtomicReference<ServerWebExchange> forwardedExchange = new AtomicReference<>();

        StepVerifier.create(filter.filter(exchange, captureChain(forwardedExchange)))
                .verifyComplete();

        assertThat(forwardedExchange.get()).isNotNull();
        assertThat(forwardedExchange.get().getResponse().getStatusCode()).isNull();
    }

    /**
     * Ensures protected routes reject requests without a bearer access token.
     */
    @Test
    void filterShouldRejectProtectedPathWithoutToken() {
        GatewayTokenAuthenticationFilter filter = new GatewayTokenAuthenticationFilter(
                properties(),
                token -> authenticatedUser(),
                (sessionId, deviceId) -> Mono.just(true)
        );
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest
                .get("/api/v1/medical-education/vocabulary/departments")
                .build());

        StepVerifier.create(filter.filter(exchange, ignored -> Mono.empty()))
                .verifyComplete();

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(readResponseBody(exchange)).contains("TOKEN_MISSING");
    }

    /**
     * Ensures valid tokens replace spoofed client identity headers with gateway-owned headers.
     */
    @Test
    void filterShouldPropagateTrustedHeadersForValidToken() {
        GatewayTokenAuthenticationFilter filter = new GatewayTokenAuthenticationFilter(
                properties(),
                token -> {
                    assertThat(token).isEqualTo("access-token");
                    return authenticatedUser();
                },
                (sessionId, deviceId) -> Mono.just(
                        sessionId.equals("session_001") && deviceId.equals("dev_test_mobile")
                )
        );
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest
                .get("/api/v1/medical-education/vocabulary/departments")
                .header(HttpHeaders.AUTHORIZATION, "Bearer access-token")
                .header(MementoLocaleHeaders.ACCEPT_LANGUAGE, "en-US")
                .header(MementoAuthHeaders.USER_ID, "spoofed")
                .build());
        AtomicReference<ServerWebExchange> forwardedExchange = new AtomicReference<>();

        StepVerifier.create(filter.filter(exchange, captureChain(forwardedExchange)))
                .verifyComplete();

        HttpHeaders headers = forwardedExchange.get().getRequest().getHeaders();
        assertThat(headers.getFirst(MementoAuthHeaders.USER_ID)).isEqualTo("10001");
        assertThat(headers.getFirst(MementoAuthHeaders.PUBLIC_USER_ID)).isEqualTo("usr_test_public");
        assertThat(headers.getFirst(MementoAuthHeaders.SESSION_ID)).isEqualTo("session_001");
        assertThat(headers.getFirst(MementoAuthHeaders.DEVICE_ID)).isEqualTo("dev_test_mobile");
        assertThat(headers.getFirst(MementoAuthHeaders.CLIENT_TYPE)).isEqualTo("APP");
        assertThat(headers.getFirst(MementoAuthHeaders.LOGIN_PROVIDER)).isEqualTo("PHONE");
        assertThat(headers.getFirst(MementoLocaleHeaders.ACCEPT_LANGUAGE)).isEqualTo("en-US");
    }

    /**
     * Ensures a remotely revoked session is rejected before the request reaches a microservice.
     */
    @Test
    void filterShouldRejectRevokedActiveSession() {
        GatewayTokenAuthenticationFilter filter = new GatewayTokenAuthenticationFilter(
                properties(),
                token -> authenticatedUser(),
                (sessionId, deviceId) -> Mono.just(false)
        );
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest
                .get("/api/v1/medical-education/vocabulary/departments")
                .header(HttpHeaders.AUTHORIZATION, "Bearer access-token")
                .build());

        StepVerifier.create(filter.filter(exchange, ignored -> Mono.empty()))
                .verifyComplete();

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(readResponseBody(exchange)).contains("SESSION_REVOKED");
    }

    private GatewayAuthProperties properties() {
        GatewayAuthProperties properties = new GatewayAuthProperties();
        properties.setEnabled(true);
        properties.setIssuer("memento-identity");
        properties.setTokenSecret("mingmingzeng-memento-med-identity-test-secret-2026");
        properties.setPermitPaths(List.of(
                "/actuator/**",
                "/api/v1/identity/auth/phone/login"
        ));
        return properties;
    }

    private GatewayAuthenticatedUser authenticatedUser() {
        return new GatewayAuthenticatedUser(
                "10001",
                "usr_test_public",
                "session_001",
                "dev_test_mobile",
                "APP",
                "PHONE"
        );
    }

    private GatewayFilterChain captureChain(AtomicReference<ServerWebExchange> forwardedExchange) {
        return exchange -> {
            forwardedExchange.set(exchange);
            return Mono.empty();
        };
    }

    private String readResponseBody(MockServerWebExchange exchange) {
        return exchange.getResponse()
                .getBodyAsString()
                .blockOptional()
                .orElse("");
    }
}
