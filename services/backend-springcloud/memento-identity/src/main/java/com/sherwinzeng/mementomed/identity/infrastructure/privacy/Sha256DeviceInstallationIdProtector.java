package com.sherwinzeng.mementomed.identity.infrastructure.privacy;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.sherwinzeng.mementomed.identity.application.device.DeviceInstallationIdProtector;
import com.sherwinzeng.mementomed.identity.application.device.IdentityDeviceException;

/**
 * Protects app installation identifiers with a server-side privacy pepper.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Component
public class Sha256DeviceInstallationIdProtector implements DeviceInstallationIdProtector {
    private final IdentityPrivacyProperties properties;

    @Autowired
    public Sha256DeviceInstallationIdProtector(IdentityPrivacyProperties properties) {
        this.properties = Objects.requireNonNull(properties, "properties must not be null");
    }

    /** Hashes one normalized installation identifier without persisting its raw value. */
    @Override
    public String protect(String installationId) {
        if (!StringUtils.hasText(installationId)) {
            throw new IdentityDeviceException("DEVICE_INSTALLATION_ID_REQUIRED", "Installation identifier is required.");
        }
        if (!StringUtils.hasText(properties.getProviderIdPepper())) {
            throw new IdentityDeviceException(
                    "IDENTITY_PRIVACY_CONFIGURATION_MISSING",
                    "IDENTITY_PROVIDER_ID_PEPPER is required to protect device identifiers."
            );
        }
        String canonicalValue = "DEVICE|" + installationId.trim() + "|" + properties.getProviderIdPepper().trim();
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(canonicalValue.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 digest is unavailable.", exception);
        }
    }
}
