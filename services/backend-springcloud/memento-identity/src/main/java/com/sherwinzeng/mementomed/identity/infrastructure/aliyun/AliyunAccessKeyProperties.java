package com.sherwinzeng.mementomed.identity.infrastructure.aliyun;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;

/**
 * Shared Aliyun access credentials used by identity infrastructure adapters.
 *
 * <p>Service-specific settings such as SMS templates and OSS buckets remain in their owning
 * adapters. Only the common access identity is centralized here.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "memento.aliyun")
public class AliyunAccessKeyProperties {
    private String accessKeyId;
    private String accessKeySecret;
}
