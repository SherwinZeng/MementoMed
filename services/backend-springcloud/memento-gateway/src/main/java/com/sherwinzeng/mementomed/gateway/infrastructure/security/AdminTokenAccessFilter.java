package com.sherwinzeng.mementomed.gateway.infrastructure.security;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpRequestDecorator;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.util.matcher.IpAddressMatcher;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import com.sherwinzeng.mementomed.common.auth.MementoAuthHeaders;

/**
 * Protects administration token issuance with a network allowlist and two private credentials.
 *
 * <p>The gateway removes both private credentials before forwarding the request. Identity receives
 * only a gateway-owned grant after all checks have passed, so government identity material never
 * crosses the public authentication boundary.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Slf4j
@Component
public class AdminTokenAccessFilter implements GlobalFilter, Ordered {
    static final String ATTR_ADMIN_TOKEN_GATEWAY_AUTHORIZED =
            "memento.gateway.adminToken.authorized";
    private static final String LOG_HEADER = "【mingmingzeng@zengxiangruiit@gmail.com】";
    private static final String IDENTITY_CREDENTIAL_FIELD = "identityCredential";
    private static final String PASSPHRASE_FIELD = "passphrase";
    private static final int FILTER_ORDER = -110;

    private final AdminTokenAccessProperties properties;
    private final ObjectMapper objectMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    /**
     * Creates the administration token access boundary.
     *
     * @param properties protected paths, network allowlist, and credential hashes
     * @param objectMapper JSON body mapper
     */
    public AdminTokenAccessFilter(
            AdminTokenAccessProperties properties,
            ObjectMapper objectMapper
    ) {
        this.properties = Objects.requireNonNull(properties, "properties must not be null");
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper must not be null");
    }

    /**
     * Authorizes an administration token request before normal bearer-token processing.
     *
     * @param exchange current gateway exchange
     * @param chain gateway filter chain
     * @return completion signal
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest sanitizedRequest = exchange.getRequest().mutate()
                .headers(headers -> headers.remove(MementoAuthHeaders.ADMIN_TOKEN_GATEWAY_GRANT))
                .build();
        ServerWebExchange sanitizedExchange = exchange.mutate().request(sanitizedRequest).build();
        String path = sanitizedRequest.getPath().pathWithinApplication().value();
        if (!isProtectedPath(path)) {
            return chain.filter(sanitizedExchange);
        }

        String sourceAddress = resolveSourceAddress(sanitizedRequest);
        if (!isAllowedSource(sourceAddress)) {
            log.warn("{} Administration token request rejected by source allowlist. path={}, sourceAddress={}",
                    LOG_HEADER, path, safeAddress(sourceAddress));
            return failure(
                    sanitizedExchange,
                    HttpStatus.FORBIDDEN,
                    "ADMIN_TOKEN_SOURCE_NOT_ALLOWED",
                    "This network source cannot request administration tokens."
            );
        }
        if (!isCredentialConfigurationReady()) {
            log.error("{} Administration token credential configuration is incomplete. path={}", LOG_HEADER, path);
            return failure(
                    sanitizedExchange,
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "ADMIN_TOKEN_CONFIGURATION_INCOMPLETE",
                    "Administration token access is not configured."
            );
        }

        Mono<Optional<DataBuffer>> requestBody = DataBufferUtils.join(
                sanitizedRequest.getBody(),
                properties.getMaximumRequestBytes()
        ).map(Optional::of).defaultIfEmpty(Optional.empty()).onErrorResume(exception -> {
                    log.warn("{} Administration token request body was rejected. path={}, sourceAddress={}, reason={}",
                            LOG_HEADER, path, safeAddress(sourceAddress), exception.getClass().getSimpleName());
                    return failure(
                            sanitizedExchange,
                            HttpStatus.BAD_REQUEST,
                            "ADMIN_TOKEN_REQUEST_INVALID",
                            "Administration token request is invalid."
                    ).then(Mono.empty());
                });
        return requestBody.flatMap(optionalBuffer -> optionalBuffer
                .map(buffer -> authorizeBodySafely(sanitizedExchange, chain, buffer, sourceAddress))
                .orElseGet(() -> failure(
                        sanitizedExchange,
                        HttpStatus.BAD_REQUEST,
                        "ADMIN_TOKEN_CREDENTIALS_REQUIRED",
                        "Administration identity credential and passphrase are required."
                )));
    }

    @Override
    public int getOrder() {
        return FILTER_ORDER;
    }

    private Mono<Void> authorizeBody(
            ServerWebExchange exchange,
            GatewayFilterChain chain,
            DataBuffer bodyBuffer,
            String sourceAddress
    ) {
        byte[] requestBytes = new byte[bodyBuffer.readableByteCount()];
        bodyBuffer.read(requestBytes);
        DataBufferUtils.release(bodyBuffer);
        ObjectNode body = readObjectBody(requestBytes);
        String identityCredential = textValue(body, IDENTITY_CREDENTIAL_FIELD);
        String passphrase = textValue(body, PASSPHRASE_FIELD);
        if (!credentialsMatch(identityCredential, passphrase)) {
            log.warn("{} Administration token credentials rejected. path={}, sourceAddress={}",
                    LOG_HEADER,
                    exchange.getRequest().getPath().pathWithinApplication().value(),
                    safeAddress(sourceAddress));
            return failure(
                    exchange,
                    HttpStatus.UNAUTHORIZED,
                    "ADMIN_TOKEN_CREDENTIALS_INVALID",
                    "Administration identity credential or passphrase is invalid."
            );
        }

        body.remove(List.of(IDENTITY_CREDENTIAL_FIELD, PASSPHRASE_FIELD));
        byte[] forwardedBody = writeBody(body);
        ServerHttpRequest requestWithHeaders = exchange.getRequest().mutate()
                .headers(headers -> {
                    headers.remove(HttpHeaders.CONTENT_LENGTH);
                    headers.setContentLength(forwardedBody.length);
                    headers.set(MementoAuthHeaders.ADMIN_TOKEN_GATEWAY_GRANT,
                            properties.getGatewayGrantSecret().trim());
                })
                .build();
        ServerHttpRequest authorizedRequest = new ServerHttpRequestDecorator(requestWithHeaders) {
            @Override
            public Flux<DataBuffer> getBody() {
                return Flux.defer(() -> Mono.just(
                        exchange.getResponse().bufferFactory().wrap(forwardedBody)
                ));
            }
        };
        log.info("{} Administration token request authorized by gateway. path={}, sourceAddress={}",
                LOG_HEADER,
                authorizedRequest.getPath().pathWithinApplication().value(),
                safeAddress(sourceAddress));
        ServerWebExchange authorizedExchange = exchange.mutate().request(authorizedRequest).build();
        authorizedExchange.getAttributes().put(ATTR_ADMIN_TOKEN_GATEWAY_AUTHORIZED, Boolean.TRUE);
        return chain.filter(authorizedExchange);
    }

    private Mono<Void> authorizeBodySafely(
            ServerWebExchange exchange,
            GatewayFilterChain chain,
            DataBuffer bodyBuffer,
            String sourceAddress
    ) {
        try {
            return authorizeBody(exchange, chain, bodyBuffer, sourceAddress);
        } catch (RuntimeException exception) {
            log.warn("{} Administration token JSON body was rejected. path={}, sourceAddress={}, reason={}",
                    LOG_HEADER,
                    exchange.getRequest().getPath().pathWithinApplication().value(),
                    safeAddress(sourceAddress),
                    exception.getClass().getSimpleName());
            return failure(
                    exchange,
                    HttpStatus.BAD_REQUEST,
                    "ADMIN_TOKEN_REQUEST_INVALID",
                    "Administration token request is invalid."
            );
        }
    }

    private ObjectNode readObjectBody(byte[] requestBytes) {
        try {
            JsonNode body = objectMapper.readTree(requestBytes);
            if (body instanceof ObjectNode objectNode) {
                return objectNode;
            }
            throw new IllegalArgumentException("Administration token request body must be a JSON object.");
        } catch (Exception exception) {
            throw new IllegalArgumentException("Administration token request body cannot be parsed.", exception);
        }
    }

    private byte[] writeBody(ObjectNode body) {
        try {
            return objectMapper.writeValueAsBytes(body);
        } catch (Exception exception) {
            throw new IllegalStateException("Sanitized administration request cannot be encoded.", exception);
        }
    }

    private String textValue(ObjectNode body, String fieldName) {
        JsonNode value = body.get(fieldName);
        return value != null && value.isTextual() ? value.textValue() : null;
    }

    private boolean credentialsMatch(String identityCredential, String passphrase) {
        if (!StringUtils.hasText(identityCredential) || !StringUtils.hasText(passphrase)) {
            return false;
        }
        boolean identityMatches = passwordEncoder.matches(
                identityCredential.trim().toUpperCase(java.util.Locale.ROOT),
                properties.getIdentityCredentialHash().trim()
        );
        boolean passphraseMatches = passwordEncoder.matches(
                passphrase,
                properties.getPassphraseHash().trim()
        );
        return identityMatches && passphraseMatches;
    }

    private boolean isCredentialConfigurationReady() {
        return StringUtils.hasText(properties.getIdentityCredentialHash())
                && StringUtils.hasText(properties.getPassphraseHash())
                && StringUtils.hasText(properties.getGatewayGrantSecret())
                && properties.getMaximumRequestBytes() > 0;
    }

    private boolean isProtectedPath(String path) {
        return properties.getProtectedPaths().stream()
                .filter(StringUtils::hasText)
                .anyMatch(pattern -> pathMatcher.match(pattern.trim(), path));
    }

    private boolean isAllowedSource(String sourceAddress) {
        if (!StringUtils.hasText(sourceAddress) || properties.getAllowedSourceAddresses().isEmpty()) {
            return false;
        }
        return properties.getAllowedSourceAddresses().stream()
                .filter(StringUtils::hasText)
                .anyMatch(cidr -> matchesAddress(cidr.trim(), sourceAddress));
    }

    private boolean matchesAddress(String cidr, String sourceAddress) {
        try {
            return new IpAddressMatcher(cidr).matches(sourceAddress);
        } catch (IllegalArgumentException exception) {
            log.error("{} Invalid administration token source CIDR configuration. cidr={}", LOG_HEADER, cidr);
            return false;
        }
    }

    private String resolveSourceAddress(ServerHttpRequest request) {
        InetSocketAddress remoteAddress = request.getRemoteAddress();
        if (remoteAddress == null || remoteAddress.getAddress() == null) {
            return null;
        }
        return remoteAddress.getAddress().getHostAddress();
    }

    private String safeAddress(String sourceAddress) {
        return StringUtils.hasText(sourceAddress) ? sourceAddress : "unresolved";
    }

    private Mono<Void> failure(
            ServerWebExchange exchange,
            HttpStatus status,
            String code,
            String message
    ) {
        byte[] body = jsonBody(code, message).getBytes(StandardCharsets.UTF_8);
        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        return exchange.getResponse().writeWith(Mono.just(exchange.getResponse().bufferFactory().wrap(body)));
    }

    private String jsonBody(String code, String message) {
        return """
                {"code":"%s","message":"%s","data":null,"timestamp":"%s"}
                """.formatted(code, message, Instant.now()).trim();
    }
}
