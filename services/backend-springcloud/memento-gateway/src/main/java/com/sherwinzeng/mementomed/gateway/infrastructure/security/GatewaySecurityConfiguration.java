package com.sherwinzeng.mementomed.gateway.infrastructure.security;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Security infrastructure configuration for the Memento Med gateway.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Configuration
@EnableConfigurationProperties(GatewayAuthProperties.class)
public class GatewaySecurityConfiguration {
}
