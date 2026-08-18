package com.sherwinzeng.mementomed.identity.infrastructure.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Baseline security configuration for identity APIs.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Configuration
public class SecurityConfiguration {
    /**
     * Configures stateless API security for authentication and user identity endpoints.
     *
     * @param http Spring Security HTTP builder
     * @return configured security filter chain
     * @throws Exception when Spring Security cannot build the filter chain
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(registry -> registry
                        .requestMatchers(
                                "/actuator/health",
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/api/v1/identity/auth/alipay/sandbox-login",
                                "/api/v1/identity/auth/apple/login",
                                "/api/v1/identity/auth/admin/**",
                                "/api/v1/identity/auth/dev-login",
                                "/api/v1/identity/auth/dev-social-login",
                                "/api/v1/identity/auth/phone/sms-code",
                                "/api/v1/identity/auth/phone/login",
                                "/api/v1/identity/auth/phone/social-binding",
                                "/api/v1/identity/auth/token/refresh",
                                "/api/v1/identity/auth/logout"
                        ).permitAll()
                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()))
                .build();
    }
}
