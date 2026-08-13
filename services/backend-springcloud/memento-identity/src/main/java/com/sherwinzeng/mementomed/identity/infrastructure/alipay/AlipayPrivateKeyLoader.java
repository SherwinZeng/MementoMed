package com.sherwinzeng.mementomed.identity.infrastructure.alipay;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.sherwinzeng.mementomed.identity.application.auth.SocialLoginException;

/**
 * Loads the Alipay application private key from secure runtime configuration.
 *
 * <p>The private key must not be committed to the repository. Use {@code ALIPAY_PRIVATE_KEY} for
 * local sandbox experiments or {@code ALIPAY_PRIVATE_KEY_PATH} for deployment environments.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Component
public class AlipayPrivateKeyLoader {
    /**
     * Loads and normalizes the Alipay application private key.
     *
     * @param properties Alipay login properties
     * @return private key text without PEM headers or whitespace
     */
    public String loadPrivateKey(AlipayLoginProperties properties) {
        if (StringUtils.hasText(properties.getPrivateKey())) {
            return normalizePrivateKey(properties.getPrivateKey());
        }
        if (StringUtils.hasText(properties.getPrivateKeyPath())) {
            return loadPrivateKeyFromPath(properties.getPrivateKeyPath());
        }
        throw new SocialLoginException(
                "ALIPAY_CONFIGURATION_MISSING",
                "ALIPAY_PRIVATE_KEY or ALIPAY_PRIVATE_KEY_PATH is required for Alipay sandbox login."
        );
    }

    private String loadPrivateKeyFromPath(String privateKeyPath) {
        try {
            return normalizePrivateKey(Files.readString(Path.of(privateKeyPath.trim()), StandardCharsets.UTF_8));
        } catch (IOException ex) {
            throw new SocialLoginException(
                    "ALIPAY_CONFIGURATION_INVALID",
                    "Failed to read Alipay private key from ALIPAY_PRIVATE_KEY_PATH.",
                    ex
            );
        }
    }

    private String normalizePrivateKey(String rawPrivateKey) {
        String normalized = rawPrivateKey
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replaceAll("\\s+", "");
        if (!StringUtils.hasText(normalized)) {
            throw new SocialLoginException(
                    "ALIPAY_CONFIGURATION_INVALID",
                    "Alipay private key is blank after normalization."
            );
        }
        return normalized;
    }
}
