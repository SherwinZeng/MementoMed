package com.sherwinzeng.mementomed.gateway.infrastructure.security;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

/**
 * Security infrastructure configuration for the Memento Med gateway.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Configuration
@EnableConfigurationProperties({GatewayAuthProperties.class, AdminTokenAccessProperties.class})
public class GatewaySecurityConfiguration {
    /**
     * Keeps Spring Security's default WebFlux chain from blocking gateway routes before routing.
     *
     * <p>Memento Med gateway authentication is handled by {@link GatewayTokenAuthenticationFilter},
     * which can forward trusted identity headers to downstream medical services.</p>
     *
     * @param http reactive Spring Security builder
     * @return gateway security filter chain
     */
    @Bean
    public SecurityWebFilterChain gatewaySecurityWebFilterChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
                .formLogin(ServerHttpSecurity.FormLoginSpec::disable)
                .logout(ServerHttpSecurity.LogoutSpec::disable)
                .authorizeExchange(exchange -> exchange.anyExchange().permitAll())
                .build();
    }
}
