package com.sherwinzeng.mementomed.common.logging;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.http.HttpHeaders;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import com.sherwinzeng.mementomed.common.auth.MementoAuthHeaders;
import com.sherwinzeng.mementomed.common.i18n.MementoLocaleHeaders;

/**
 * Detailed servlet request logging for business services behind the gateway.
 *
 * <p>The filter intentionally logs metadata instead of request or response bodies. This keeps
 * medical learning and authentication flows traceable without dumping passwords, tokens, SMS
 * codes, avatars, or other sensitive payloads into logs.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Slf4j
public class MementoServletRequestLoggingFilter extends OncePerRequestFilter {
    private final String serviceName;

    public MementoServletRequestLoggingFilter(String serviceName) {
        this.serviceName = MementoLogContext.valueOrUnknown(serviceName);
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String traceId = MementoLogContext.resolveTraceId(request.getHeader(MementoLogContext.TRACE_ID_HEADER));
        long startedAtNanos = System.nanoTime();
        ContentCachingRequestWrapper requestWrapper = new ContentCachingRequestWrapper(request);
        ContentCachingResponseWrapper responseWrapper = new ContentCachingResponseWrapper(response);
        responseWrapper.setHeader(MementoLogContext.TRACE_ID_HEADER, traceId);
        MDC.put(MementoLogContext.MDC_TRACE_ID, traceId);
        MDC.put(MementoLogContext.MDC_SERVICE, serviceName);

        log.info(
                "{} service_request_start service={} traceId={} method={} uri={} query={} remote={} headers={} auth={}",
                MementoLogContext.LOG_TITLE,
                serviceName,
                traceId,
                request.getMethod(),
                request.getRequestURI(),
                MementoLogContext.valueOrUnknown(request.getQueryString()),
                remoteAddress(request),
                requestHeaders(request),
                authHeaders(request)
        );

        try {
            filterChain.doFilter(requestWrapper, responseWrapper);
            long durationMs = durationMs(startedAtNanos);
            log.info(
                    "{} service_request_end service={} traceId={} method={} uri={} status={} durationMs={} requestBytes={} responseBytes={} auth={}",
                    MementoLogContext.LOG_TITLE,
                    serviceName,
                    traceId,
                    request.getMethod(),
                    request.getRequestURI(),
                    responseWrapper.getStatus(),
                    durationMs,
                    requestWrapper.getContentAsByteArray().length,
                    responseWrapper.getContentAsByteArray().length,
                    authHeaders(request)
            );
        } catch (ServletException | IOException | RuntimeException exception) {
            long durationMs = durationMs(startedAtNanos);
            log.error(
                    "{} service_request_error service={} traceId={} method={} uri={} durationMs={} exception={} message={}",
                    MementoLogContext.LOG_TITLE,
                    serviceName,
                    traceId,
                    request.getMethod(),
                    request.getRequestURI(),
                    durationMs,
                    exception.getClass().getSimpleName(),
                    exception.getMessage(),
                    exception
            );
            throw exception;
        } finally {
            try {
                responseWrapper.copyBodyToResponse();
            } finally {
                MDC.remove(MementoLogContext.MDC_TRACE_ID);
                MDC.remove(MementoLogContext.MDC_SERVICE);
            }
        }
    }

    private Map<String, String> requestHeaders(HttpServletRequest request) {
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("host", request.getHeader(HttpHeaders.HOST));
        headers.put("accept", request.getHeader(HttpHeaders.ACCEPT));
        headers.put("acceptLanguage", request.getHeader(MementoLocaleHeaders.ACCEPT_LANGUAGE));
        headers.put("contentType", request.getContentType());
        headers.put("contentLength", String.valueOf(request.getContentLengthLong()));
        headers.put("userAgent", request.getHeader(HttpHeaders.USER_AGENT));
        headers.put("referer", request.getHeader(HttpHeaders.REFERER));
        return normalize(headers);
    }

    private Map<String, String> authHeaders(HttpServletRequest request) {
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("userId", request.getHeader(MementoAuthHeaders.USER_ID));
        headers.put("publicUserId", request.getHeader(MementoAuthHeaders.PUBLIC_USER_ID));
        headers.put("sessionId", request.getHeader(MementoAuthHeaders.SESSION_ID));
        headers.put("deviceId", request.getHeader(MementoAuthHeaders.DEVICE_ID));
        headers.put("clientType", request.getHeader(MementoAuthHeaders.CLIENT_TYPE));
        headers.put("loginProvider", request.getHeader(MementoAuthHeaders.LOGIN_PROVIDER));
        return normalize(headers);
    }

    private Map<String, String> normalize(Map<String, String> headers) {
        headers.replaceAll((key, value) -> MementoLogContext.valueOrUnknown(value));
        return headers;
    }

    private String remoteAddress(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        return MementoLogContext.valueOrUnknown(request.getRemoteAddr());
    }

    private long durationMs(long startedAtNanos) {
        return Math.max(0, (System.nanoTime() - startedAtNanos) / 1_000_000);
    }
}
