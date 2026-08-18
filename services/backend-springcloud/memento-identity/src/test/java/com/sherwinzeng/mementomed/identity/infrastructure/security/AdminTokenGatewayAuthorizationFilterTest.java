package com.sherwinzeng.mementomed.identity.infrastructure.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import com.sherwinzeng.mementomed.common.auth.MementoAuthHeaders;

/**
 * Verifies that identity accepts administration token operations only from the trusted gateway.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class AdminTokenGatewayAuthorizationFilterTest {
    private static final String TEST_GRANT = "test-gateway-grant-secret";

    /** Rejects direct calls that do not carry the private gateway grant. */
    @Test
    void filterShouldRejectDirectAdministrationTokenRequest() throws Exception {
        AdminTokenGatewayAuthorizationFilter filter = filter();
        MockHttpServletRequest request = request();
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, new MockFilterChain());

        assertThat(response.getStatus()).isEqualTo(403);
        assertThat(response.getContentAsString()).contains("ADMIN_TOKEN_GATEWAY_GRANT_REQUIRED");
    }

    /** Allows the gateway-approved request to reach the administration token controller. */
    @Test
    void filterShouldAcceptMatchingGatewayGrant() throws Exception {
        AdminTokenGatewayAuthorizationFilter filter = filter();
        MockHttpServletRequest request = request();
        request.addHeader(MementoAuthHeaders.ADMIN_TOKEN_GATEWAY_GRANT, TEST_GRANT);
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean invoked = new AtomicBoolean();

        filter.doFilter(request, response, (ignoredRequest, ignoredResponse) -> invoked.set(true));

        assertThat(invoked).isTrue();
        assertThat(response.getStatus()).isEqualTo(200);
    }

    private AdminTokenGatewayAuthorizationFilter filter() {
        AdminTokenGatewayProperties properties = new AdminTokenGatewayProperties();
        properties.setGatewayGrantSecret(TEST_GRANT);
        return new AdminTokenGatewayAuthorizationFilter(properties);
    }

    private MockHttpServletRequest request() {
        return new MockHttpServletRequest("POST", "/api/v1/identity/auth/admin/dev-login");
    }
}
