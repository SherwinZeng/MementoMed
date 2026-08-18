package com.sherwinzeng.mementomed.identity.infrastructure.security;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Shared secret used to authenticate gateway-approved administration token requests.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "memento.identity.admin-token-access")
public class AdminTokenGatewayProperties {
    private String gatewayGrantSecret = "";
}
