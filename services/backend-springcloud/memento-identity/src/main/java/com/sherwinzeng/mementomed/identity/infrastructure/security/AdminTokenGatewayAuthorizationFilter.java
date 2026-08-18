package com.sherwinzeng.mementomed.identity.infrastructure.security;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Objects;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import com.sherwinzeng.mementomed.common.auth.MementoAuthHeaders;

/**
 * Accepts administration token operations only after the gateway has authorized the caller.
 *
 * <p>This defense-in-depth filter prevents direct identity-service calls from bypassing the
 * gateway source allowlist and private credential verification.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 20)
public class AdminTokenGatewayAuthorizationFilter extends OncePerRequestFilter {
    private static final String LOG_HEADER = "【mingmingzeng@zengxiangruiit@gmail.com】";
    private static final String ADMIN_TOKEN_PATH = "/api/v1/identity/auth/admin/**";

    private final AdminTokenGatewayProperties properties;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    /**
     * Creates the internal gateway authorization filter.
     *
     * @param properties gateway grant secret configuration
     */
    public AdminTokenGatewayAuthorizationFilter(AdminTokenGatewayProperties properties) {
        this.properties = Objects.requireNonNull(properties, "properties must not be null");
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !pathMatcher.match(ADMIN_TOKEN_PATH, request.getRequestURI());
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        if (!StringUtils.hasText(properties.getGatewayGrantSecret())) {
            log.error("{} Identity rejected administration token request because the gateway grant is not configured. path={}",
                    LOG_HEADER, request.getRequestURI());
            writeFailure(
                    response,
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "ADMIN_TOKEN_GATEWAY_GRANT_NOT_CONFIGURED",
                    "Administration token access is not configured."
            );
            return;
        }

        String presentedGrant = request.getHeader(MementoAuthHeaders.ADMIN_TOKEN_GATEWAY_GRANT);
        if (!constantTimeEquals(properties.getGatewayGrantSecret().trim(), presentedGrant)) {
            log.warn("{} Identity rejected a direct administration token request. path={}, remoteAddress={}",
                    LOG_HEADER, request.getRequestURI(), request.getRemoteAddr());
            writeFailure(
                    response,
                    HttpStatus.FORBIDDEN,
                    "ADMIN_TOKEN_GATEWAY_GRANT_REQUIRED",
                    "Administration tokens can be requested only through the trusted gateway."
            );
            return;
        }

        filterChain.doFilter(request, response);
    }

    private boolean constantTimeEquals(String expected, String presented) {
        if (!StringUtils.hasText(presented)) {
            return false;
        }
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                presented.trim().getBytes(StandardCharsets.UTF_8)
        );
    }

    private void writeFailure(
            HttpServletResponse response,
            HttpStatus status,
            String code,
            String message
    ) throws IOException {
        response.setStatus(status.value());
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write("""
                {"code":"%s","message":"%s","data":null,"timestamp":"%s"}
                """.formatted(code, message, Instant.now()).trim());
    }
}
