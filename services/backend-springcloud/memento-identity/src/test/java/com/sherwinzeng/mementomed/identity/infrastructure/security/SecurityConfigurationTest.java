package com.sherwinzeng.mementomed.identity.infrastructure.security;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Security regression tests for authentication endpoints used before tokens exist.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@SpringBootTest(
        classes = SecurityConfigurationTest.ProbeApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.MOCK,
        properties = {
                "spring.cloud.nacos.config.enabled=false",
                "spring.cloud.nacos.discovery.enabled=false",
                "spring.cloud.discovery.enabled=false"
        }
)
@AutoConfigureMockMvc
class SecurityConfigurationTest {
    @Autowired
    private MockMvc mockMvc;

    /**
     * Ensures development social login can start before an access token exists.
     */
    @Test
    void devSocialLoginShouldBePublic() throws Exception {
        mockMvc.perform(post("/api/v1/identity/auth/dev-social-login"))
                .andExpect(status().isNoContent());
    }

    /**
     * Ensures mandatory phone binding can finish before an access token exists.
     */
    @Test
    void socialPhoneBindingShouldBePublic() throws Exception {
        mockMvc.perform(post("/api/v1/identity/auth/phone/social-binding"))
                .andExpect(status().isNoContent());
    }

    /**
     * Ensures token refresh and logout remain usable after an access token expires.
     */
    @Test
    void sessionLifecycleEndpointsShouldBePublic() throws Exception {
        mockMvc.perform(post("/api/v1/identity/auth/token/refresh"))
                .andExpect(status().isNoContent());
        mockMvc.perform(post("/api/v1/identity/auth/logout"))
                .andExpect(status().isNoContent());
    }

    /**
     * Provides minimal endpoint probes and JWT infrastructure for security tests.
     */
    @SpringBootConfiguration
    @EnableAutoConfiguration(exclude = DataSourceAutoConfiguration.class)
    @Import(SecurityConfiguration.class)
    static class ProbeApplication {
        @Bean
        JwtDecoder jwtDecoder() {
            return token -> {
                throw new IllegalArgumentException("JWT decoding must not run for public endpoints.");
            };
        }

        @Bean
        PublicEndpointProbeController publicEndpointProbeController() {
            return new PublicEndpointProbeController();
        }
    }

    @RestController
    static class PublicEndpointProbeController {
        @PostMapping({
                "/api/v1/identity/auth/dev-social-login",
                "/api/v1/identity/auth/phone/social-binding",
                "/api/v1/identity/auth/token/refresh",
                "/api/v1/identity/auth/logout"
        })
        ResponseEntity<Void> probe() {
            return ResponseEntity.noContent().build();
        }
    }
}
