package com.sherwinzeng.mementomed.identity.infrastructure.apple;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Registers strongly typed Sign in with Apple infrastructure configuration.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Configuration
@EnableConfigurationProperties(AppleLoginProperties.class)
public class AppleLoginConfiguration {
}
