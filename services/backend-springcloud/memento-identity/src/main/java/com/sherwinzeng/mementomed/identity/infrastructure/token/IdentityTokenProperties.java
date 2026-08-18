package com.sherwinzeng.mementomed.identity.infrastructure.token;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;

/**
 * Configuration properties for Memento Med access and refresh tokens.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "memento.identity.token")
public class IdentityTokenProperties {
    private String issuer = "memento-identity";
    private Duration accessTokenTtl = Duration.ofHours(2);
    private Duration adminAccessTokenTtl = Duration.ofMinutes(15);
    private Duration refreshTokenTtl = Duration.ofDays(30);
    private String secret = "";
}
