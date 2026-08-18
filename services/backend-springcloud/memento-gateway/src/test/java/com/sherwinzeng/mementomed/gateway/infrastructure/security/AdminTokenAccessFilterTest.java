package com.sherwinzeng.mementomed.gateway.infrastructure.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import com.sherwinzeng.mementomed.common.auth.MementoAuthHeaders;

/**
 * Verifies the administration token source allowlist and private credential boundary.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class AdminTokenAccessFilterTest {
    private static final String TEST_IDENTITY = "110101199001010010";
    private static final String TEST_PASSPHRASE = "test-medical-admin-passphrase";
    private static final String TEST_GRANT = "test-gateway-grant-secret";

    /** Rejects a valid credential body when its TCP source is outside the configured network. */
    @Test
    void filterShouldRejectSourceOutsideAllowlist() {
        AdminTokenAccessFilter filter = filter(List.of("127.0.0.1/32"));
        MockServerWebExchange exchange = exchange(
                "10.20.30.40",
                TEST_IDENTITY,
                TEST_PASSPHRASE
        );

        StepVerifier.create(filter.filter(exchange, ignored -> Mono.empty()))
                .verifyComplete();

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(exchange.getResponse().getBodyAsString().block()).contains("ADMIN_TOKEN_SOURCE_NOT_ALLOWED");
    }

    /** Removes private credentials and adds the internal grant after all checks succeed. */
    @Test
    void filterShouldSanitizeAuthorizedRequestAndAddGatewayGrant() {
        AdminTokenAccessFilter filter = filter(List.of("127.0.0.1/32"));
        MockServerWebExchange exchange = exchange(
                "127.0.0.1",
                TEST_IDENTITY,
                TEST_PASSPHRASE
        );
        AtomicReference<ServerWebExchange> forwarded = new AtomicReference<>();

        StepVerifier.create(filter.filter(exchange, captureChain(forwarded)))
                .verifyComplete();

        ServerWebExchange forwardedExchange = forwarded.get();
        assertThat(forwardedExchange).isNotNull();
        assertThat(exchange.getResponse().getStatusCode()).isNull();
        assertThat(forwardedExchange.getRequest().getHeaders()
                .getFirst(MementoAuthHeaders.ADMIN_TOKEN_GATEWAY_GRANT)).isEqualTo(TEST_GRANT);
        Boolean gatewayAuthorized = forwardedExchange.getAttribute(
                AdminTokenAccessFilter.ATTR_ADMIN_TOKEN_GATEWAY_AUTHORIZED
        );
        assertThat(gatewayAuthorized).isTrue();
        String body = DataBufferUtils.join(forwardedExchange.getRequest().getBody())
                .map(buffer -> {
                    byte[] bytes = new byte[buffer.readableByteCount()];
                    buffer.read(bytes);
                    DataBufferUtils.release(buffer);
                    return new String(bytes, StandardCharsets.UTF_8);
                })
                .block();
        assertThat(body)
                .contains("admin-web-test")
                .doesNotContain(TEST_IDENTITY)
                .doesNotContain(TEST_PASSPHRASE)
                .doesNotContain("identityCredential")
                .doesNotContain("passphrase");
    }

    /** Rejects invalid credentials without forwarding any private material. */
    @Test
    void filterShouldRejectInvalidPrivateCredential() {
        AdminTokenAccessFilter filter = filter(List.of("127.0.0.1/32"));
        MockServerWebExchange exchange = exchange(
                "127.0.0.1",
                TEST_IDENTITY,
                "incorrect-passphrase"
        );

        StepVerifier.create(filter.filter(exchange, ignored -> {
                    throw new AssertionError("Invalid credentials must not reach identity.");
                }))
                .verifyComplete();

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(exchange.getResponse().getBodyAsString().block()).contains("ADMIN_TOKEN_CREDENTIALS_INVALID");
    }

    private AdminTokenAccessFilter filter(List<String> allowedSources) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(4);
        AdminTokenAccessProperties properties = new AdminTokenAccessProperties();
        properties.setAllowedSourceAddresses(allowedSources);
        properties.setIdentityCredentialHash(encoder.encode(TEST_IDENTITY));
        properties.setPassphraseHash(encoder.encode(TEST_PASSPHRASE));
        properties.setGatewayGrantSecret(TEST_GRANT);
        return new AdminTokenAccessFilter(properties, new ObjectMapper());
    }

    private MockServerWebExchange exchange(
            String sourceAddress,
            String identityCredential,
            String passphrase
    ) {
        String body = """
                {
                  "identityCredential":"%s",
                  "passphrase":"%s",
                  "deviceId":"admin-web-test",
                  "deviceName":"Memento Med Admin Test"
                }
                """.formatted(identityCredential, passphrase);
        return MockServerWebExchange.from(MockServerHttpRequest
                .post("/api/v1/identity/auth/admin/dev-login")
                .remoteAddress(new InetSocketAddress(sourceAddress, 49152))
                .body(body));
    }

    private GatewayFilterChain captureChain(AtomicReference<ServerWebExchange> forwarded) {
        return exchange -> {
            forwarded.set(exchange);
            return Mono.empty();
        };
    }
}
