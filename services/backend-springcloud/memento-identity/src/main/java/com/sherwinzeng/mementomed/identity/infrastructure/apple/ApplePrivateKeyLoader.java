package com.sherwinzeng.mementomed.identity.infrastructure.apple;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.interfaces.ECPrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.sherwinzeng.mementomed.identity.application.auth.SocialLoginException;

/**
 * Loads the Apple ES256 private key from an injected secret or mounted file.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Component
public class ApplePrivateKeyLoader {
    private final AppleLoginProperties properties;

    @Autowired
    public ApplePrivateKeyLoader(AppleLoginProperties properties) {
        this.properties = Objects.requireNonNull(properties, "properties must not be null");
    }

    /** Returns the configured PKCS#8 EC private key without logging secret material. */
    public ECPrivateKey load() {
        String pem = readConfiguredKey();
        try {
            byte[] encodedKey = Base64.getDecoder().decode(normalizePem(pem));
            PrivateKey privateKey = KeyFactory.getInstance("EC")
                    .generatePrivate(new PKCS8EncodedKeySpec(encodedKey));
            if (privateKey instanceof ECPrivateKey ecPrivateKey) {
                return ecPrivateKey;
            }
            throw configurationInvalid("Configured Apple key is not an EC private key.", null);
        } catch (IllegalArgumentException exception) {
            throw configurationInvalid("Configured Apple private key is not valid PEM base64.", exception);
        } catch (Exception exception) {
            throw configurationInvalid("Configured Apple private key cannot be parsed.", exception);
        }
    }

    private String readConfiguredKey() {
        if (StringUtils.hasText(properties.getPrivateKey())) {
            return properties.getPrivateKey().trim();
        }
        if (!StringUtils.hasText(properties.getPrivateKeyPath())) {
            throw new SocialLoginException(
                    "APPLE_CONFIGURATION_MISSING",
                    "identity.auth.apple.configuration-missing",
                    "APPLE_PRIVATE_KEY or APPLE_PRIVATE_KEY_PATH is required."
            );
        }
        try {
            return Files.readString(Path.of(properties.getPrivateKeyPath().trim()), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw configurationInvalid("Apple private key file cannot be read.", exception);
        }
    }

    private String normalizePem(String value) {
        return value
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replaceAll("\\s+", "");
    }

    private SocialLoginException configurationInvalid(String message, Throwable cause) {
        return new SocialLoginException(
                "APPLE_CONFIGURATION_INVALID",
                "identity.auth.apple.configuration-invalid",
                message,
                cause
        );
    }
}
