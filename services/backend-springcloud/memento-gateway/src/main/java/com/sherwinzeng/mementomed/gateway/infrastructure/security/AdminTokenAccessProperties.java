package com.sherwinzeng.mementomed.gateway.infrastructure.security;

import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Runtime controls for issuing administration tokens through the gateway.
 *
 * <p>Identity credentials and passphrases are represented only by adaptive password hashes.
 * Plain clinical administrator credentials must never enter configuration or application logs.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "memento.gateway.admin-token-access")
public class AdminTokenAccessProperties {
    private List<String> protectedPaths = new ArrayList<>(List.of(
            "/api/v1/identity/auth/admin/**"
    ));

    private List<String> allowedSourceAddresses = new ArrayList<>(List.of(
            "127.0.0.1/32",
            "::1/128"
    ));

    private String identityCredentialHash = "";

    private String passphraseHash = "";

    private String gatewayGrantSecret = "";

    private int maximumRequestBytes = 8192;
}
