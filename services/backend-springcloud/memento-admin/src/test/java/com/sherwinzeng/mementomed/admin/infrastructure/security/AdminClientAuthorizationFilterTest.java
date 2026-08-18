package com.sherwinzeng.mementomed.admin.infrastructure.security;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import com.sherwinzeng.mementomed.common.auth.MementoAuthHeaders;

/**
 * Verifies that administration APIs accept only the trusted ADMIN client surface.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class AdminClientAuthorizationFilterTest {
    private final AdminClientAuthorizationFilter filter = new AdminClientAuthorizationFilter(
            new ObjectMapper().findAndRegisterModules());

    @Test
    void rejectsRequestsWithoutTrustedClientType() throws Exception {
        MockHttpServletRequest request = request();
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, new MockFilterChain());

        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(response.getContentAsString()).contains("ADMIN_AUTHENTICATION_REQUIRED");
    }

    @Test
    void rejectsAuthenticatedNonAdminClients() throws Exception {
        MockHttpServletRequest request = request();
        request.addHeader(MementoAuthHeaders.CLIENT_TYPE, "APP");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, new MockFilterChain());

        assertThat(response.getStatus()).isEqualTo(403);
        assertThat(response.getContentAsString()).contains("ADMIN_ACCESS_DENIED");
    }

    @Test
    void permitsAuthenticatedAdminClients() throws Exception {
        MockHttpServletRequest request = request();
        request.addHeader(MementoAuthHeaders.CLIENT_TYPE, "ADMIN");
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertThat(chain.getRequest()).isSameAs(request);
        assertThat(response.getStatus()).isEqualTo(200);
    }

    private MockHttpServletRequest request() {
        return new MockHttpServletRequest("GET", "/api/v1/admin/medical-catalog/terms");
    }
}
