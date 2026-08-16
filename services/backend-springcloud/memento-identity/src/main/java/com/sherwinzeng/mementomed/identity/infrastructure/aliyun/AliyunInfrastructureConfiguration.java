package com.sherwinzeng.mementomed.identity.infrastructure.aliyun;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Enables shared Aliyun infrastructure credentials for the identity service.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Configuration
@EnableConfigurationProperties(AliyunAccessKeyProperties.class)
public class AliyunInfrastructureConfiguration {
}
