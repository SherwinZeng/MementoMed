package com.sherwinzeng.mementomed.identity.infrastructure.privacy;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;

/**
 * Configuration properties for protecting third-party medical learner identifiers.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "memento.identity.privacy")
public class IdentityPrivacyProperties {
    private String providerIdPepper = "";
    private String providerIdEncryptionKey = "";
}
