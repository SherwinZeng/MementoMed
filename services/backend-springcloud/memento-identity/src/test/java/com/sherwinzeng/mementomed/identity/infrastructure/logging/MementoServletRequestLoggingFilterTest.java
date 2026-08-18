package com.sherwinzeng.mementomed.identity.infrastructure.logging;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicBoolean;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import com.sherwinzeng.mementomed.common.auth.MementoAuthHeaders;
import com.sherwinzeng.mementomed.common.logging.MementoLogContext;
import com.sherwinzeng.mementomed.common.logging.MementoServletRequestLoggingFilter;

/**
 * Unit tests for service-side request trace logging.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class MementoServletRequestLoggingFilterTest {
    @Test
    void filterShouldPropagateTraceIdAndClearMdc() throws ServletException, IOException {
        MementoServletRequestLoggingFilter filter = new MementoServletRequestLoggingFilter("memento-identity");
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/identity/account/profile");
        request.addHeader(MementoLogContext.TRACE_ID_HEADER, "trace-from-gateway");
        request.addHeader(MementoAuthHeaders.PUBLIC_USER_ID, "usr_test_public");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean chainCalled = new AtomicBoolean(false);
        FilterChain filterChain = (servletRequest, servletResponse) -> {
            chainCalled.set(true);
            assertThat(MDC.get(MementoLogContext.MDC_TRACE_ID)).isEqualTo("trace-from-gateway");
            servletResponse.setContentType("application/json");
            servletResponse.getWriter().write("{\"ok\":true}");
            ((jakarta.servlet.http.HttpServletResponse) servletResponse).setStatus(HttpStatus.ACCEPTED.value());
        };

        filter.doFilter(request, response, filterChain);

        assertThat(chainCalled).isTrue();
        assertThat(response.getHeader(MementoLogContext.TRACE_ID_HEADER)).isEqualTo("trace-from-gateway");
        assertThat(response.getStatus()).isEqualTo(HttpStatus.ACCEPTED.value());
        assertThat(response.getContentAsString()).contains("\"ok\":true");
        assertThat(MDC.get(MementoLogContext.MDC_TRACE_ID)).isNull();
    }

    @Test
    void filterShouldCreateTraceIdWhenMissing() throws ServletException, IOException {
        MementoServletRequestLoggingFilter filter = new MementoServletRequestLoggingFilter("memento-identity");
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/identity/auth/dev-login");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = (servletRequest, servletResponse) ->
                ((jakarta.servlet.http.HttpServletResponse) servletResponse).setStatus(HttpStatus.NO_CONTENT.value());

        filter.doFilter(request, response, filterChain);

        assertThat(response.getHeader(MementoLogContext.TRACE_ID_HEADER)).isNotBlank();
        assertThat(MDC.get(MementoLogContext.MDC_TRACE_ID)).isNull();
    }
}
