package com.sherwinzeng.mementomed.identity.application.auth.phone;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Objects;

/**
 * Builds purpose-isolated Redis namespaces for phone verification codes.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public final class PhoneVerificationContext {
    private PhoneVerificationContext() {
    }

    /**
     * Preserves the existing key format for ordinary phone login.
     *
     * @param phoneNumberHash protected phone number hash
     * @return login verification context
     */
    public static String login(String phoneNumberHash) {
        return requireText(phoneNumberHash, "phoneNumberHash");
    }

    /**
     * Isolates a binding code to one phone number and one social binding ticket.
     *
     * @param phoneNumberHash protected phone number hash
     * @param bindingTicket opaque social binding ticket
     * @return social phone binding verification context
     */
    public static String socialBinding(String phoneNumberHash, String bindingTicket) {
        return requireText(phoneNumberHash, "phoneNumberHash")
                + ":bind-phone:"
                + sha256(requireText(bindingTicket, "bindingTicket"));
    }

    /**
     * Isolates current-phone verification for one authenticated social account operation.
     *
     * @param phoneNumberHash protected phone number hash
     * @param bindingTicket authenticated account binding ticket
     * @return account social binding verification context
     */
    public static String accountSocialBinding(String phoneNumberHash, String bindingTicket) {
        return requireText(phoneNumberHash, "phoneNumberHash")
                + ":verify-social-account:"
                + sha256(requireText(bindingTicket, "bindingTicket"));
    }

    /**
     * Isolates current-phone verification to one authenticated account device.
     *
     * @param phoneNumberHash protected phone number hash
     * @param publicDeviceId public account-scoped device identifier
     * @return trusted-device verification context
     */
    public static String deviceTrust(String phoneNumberHash, String publicDeviceId) {
        return requireText(phoneNumberHash, "phoneNumberHash")
                + ":trust-device:"
                + sha256(requireText(publicDeviceId, "publicDeviceId"));
    }

    private static String requireText(String value, String name) {
        Objects.requireNonNull(value, name + " must not be null");
        String normalized = value.trim();
        if (normalized.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return normalized;
    }

    private static String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 digest is unavailable", exception);
        }
    }
}
