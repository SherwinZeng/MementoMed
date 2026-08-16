package com.sherwinzeng.mementomed.identity.infrastructure.avatar;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Enables typed Aliyun OSS avatar configuration.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Configuration
@EnableConfigurationProperties(IdentityAvatarOssProperties.class)
public class IdentityAvatarOssConfiguration {
}
