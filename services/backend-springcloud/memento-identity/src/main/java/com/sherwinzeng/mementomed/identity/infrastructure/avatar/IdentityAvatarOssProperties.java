package com.sherwinzeng.mementomed.identity.infrastructure.avatar;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;

/**
 * Aliyun OSS configuration for user-managed identity avatars.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "memento.identity.avatar.oss")
public class IdentityAvatarOssProperties {
    private boolean enabled;
    private String endpoint;
    private String bucket;
    private String objectPrefix = "identity/avatars/";
    private String publicBaseUrl;
}
