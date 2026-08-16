package com.sherwinzeng.mementomed.identity.infrastructure.apple;

import java.time.Duration;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * External configuration for Sign in with Apple server verification.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "memento.identity.social-login.apple")
public class AppleLoginProperties {
    private boolean enabled;
    private String clientId = "com.mingmingzeng.mementoMedApp";
    private String teamId;
    private String keyId;
    private String privateKey;
    private String privateKeyPath;
    private String issuer = "https://appleid.apple.com";
    private String jwkSetUri = "https://appleid.apple.com/auth/keys";
    private String tokenEndpoint = "https://appleid.apple.com/auth/token";
    private Duration clientSecretTtl = Duration.ofDays(180);
}
