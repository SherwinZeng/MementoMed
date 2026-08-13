package com.sherwinzeng.mementomed.identity.infrastructure.privacy;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Privacy infrastructure configuration for protected medical learner identifiers.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Configuration
@EnableConfigurationProperties(IdentityPrivacyProperties.class)
public class IdentityPrivacyConfiguration {
}
