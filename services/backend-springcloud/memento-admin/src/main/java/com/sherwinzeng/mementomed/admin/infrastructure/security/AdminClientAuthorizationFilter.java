package com.sherwinzeng.mementomed.admin.infrastructure.security;

import java.io.IOException;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import com.sherwinzeng.mementomed.common.auth.MementoAuthHeaders;
import com.sherwinzeng.mementomed.common.interfaces.rest.ApiResponse;
import com.sherwinzeng.mementomed.common.logging.MementoLogContext;

/**
 * Restricts administration APIs to identities authenticated for the ADMIN client surface.
 *
 * <p>The API gateway removes untrusted identity headers and writes the verified client type before
 * routing. The Admin service remains bound to an internal address by default so callers cannot
 * bypass that trusted gateway boundary.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Slf4j
@Component
public class AdminClientAuthorizationFilter extends OncePerRequestFilter {
    private static final String ADMIN_CLIENT_TYPE = "ADMIN";

    private final ObjectMapper objectMapper;

    @Autowired
    public AdminClientAuthorizationFilter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/api/v1/admin/");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String clientType = request.getHeader(MementoAuthHeaders.CLIENT_TYPE);
        if (!StringUtils.hasText(clientType)) {
            reject(request, response, HttpServletResponse.SC_UNAUTHORIZED,
                    "ADMIN_AUTHENTICATION_REQUIRED", "An authenticated administration session is required.");
            return;
        }
        if (!ADMIN_CLIENT_TYPE.equalsIgnoreCase(clientType.trim())) {
            reject(request, response, HttpServletResponse.SC_FORBIDDEN,
                    "ADMIN_ACCESS_DENIED", "This account is not authorized for administration APIs.");
            return;
        }
        filterChain.doFilter(request, response);
    }

    private void reject(
            HttpServletRequest request,
            HttpServletResponse response,
            int status,
            String code,
            String message
    ) throws IOException {
        log.warn("{} Rejected administration request. method={}, path={}, status={}, code={}",
                MementoLogContext.LOG_TITLE,
                request.getMethod(),
                request.getRequestURI(),
                status,
                code);
        response.setStatus(status);
        response.setCharacterEncoding(java.nio.charset.StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getOutputStream(), ApiResponse.failure(code, message));
    }
}
