package com.sherwinzeng.mementomed.gateway.infrastructure.security;

import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Runtime properties for gateway access token authentication.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "memento.gateway.auth")
public class GatewayAuthProperties {
    private boolean enabled = true;

    private String issuer = "memento-identity";

    private String tokenSecret = "";

    private List<String> permitPaths = new ArrayList<>();
}
