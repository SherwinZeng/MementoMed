package com.sherwinzeng.mementomed.identity.infrastructure.privacy;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Objects;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.sherwinzeng.mementomed.identity.application.auth.SocialLoginException;
import com.sherwinzeng.mementomed.identity.application.auth.phone.PhoneNumberProtector;
import com.sherwinzeng.mementomed.identity.application.auth.phone.PhoneNumberRevealer;
import com.sherwinzeng.mementomed.identity.domain.phone.PhoneNumber;
import com.sherwinzeng.mementomed.identity.domain.phone.ProtectedPhoneNumber;

/**
 * Protects phone numbers with deterministic hashing and AES-GCM encryption.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Component
public class AesGcmPhoneNumberProtector implements PhoneNumberProtector, PhoneNumberRevealer {
    private static final String HASH_ALGORITHM = "SHA-256";
    private static final String AES_ALGORITHM = "AES";
    private static final String AES_GCM_TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int AES_GCM_IV_BYTES = 12;
    private static final int AES_GCM_TAG_BITS = 128;
    private static final int AES_128_BYTES = 16;
    private static final int AES_192_BYTES = 24;
    private static final int AES_256_BYTES = 32;

    private final IdentityPrivacyProperties properties;
    private final SecureRandom secureRandom = new SecureRandom();

    @Autowired
    public AesGcmPhoneNumberProtector(IdentityPrivacyProperties properties) {
        this.properties = Objects.requireNonNull(properties, "properties must not be null");
    }

    /**
     * Protects a verified phone number before persistence or Redis lookup.
     *
     * @param phoneNumber normalized phone number
     * @return protected phone number data
     */
    @Override
    public ProtectedPhoneNumber protect(PhoneNumber phoneNumber) {
        Objects.requireNonNull(phoneNumber, "phoneNumber must not be null");
        String pepper = requireText(properties.getProviderIdPepper(), "IDENTITY_PROVIDER_ID_PEPPER");
        byte[] encryptionKey = resolveAesKey(requireText(
                properties.getProviderIdEncryptionKey(),
                "IDENTITY_PROVIDER_ID_ENCRYPTION_KEY"
        ));
        return new ProtectedPhoneNumber(
                hashPhoneNumber(phoneNumber, pepper),
                encryptPhoneNumber(phoneNumber.value(), encryptionKey)
        );
    }

    /**
     * Decrypts a phone number for an authorized internal identity workflow.
     *
     * @param encryptedPhoneNumber encrypted phone number from identity storage
     * @return validated normalized phone number
     */
    @Override
    public PhoneNumber reveal(String encryptedPhoneNumber) {
        String encryptedValue = requireText(encryptedPhoneNumber, "encrypted phone number");
        byte[] encryptionKey = resolveAesKey(requireText(
                properties.getProviderIdEncryptionKey(),
                "IDENTITY_PROVIDER_ID_ENCRYPTION_KEY"
        ));
        try {
            byte[] storagePayload = Base64.getUrlDecoder().decode(encryptedValue);
            if (storagePayload.length <= AES_GCM_IV_BYTES) {
                throw new GeneralSecurityException("Encrypted phone number payload is incomplete.");
            }
            byte[] iv = new byte[AES_GCM_IV_BYTES];
            byte[] encryptedPayload = new byte[storagePayload.length - AES_GCM_IV_BYTES];
            ByteBuffer buffer = ByteBuffer.wrap(storagePayload);
            buffer.get(iv);
            buffer.get(encryptedPayload);
            Cipher cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION);
            cipher.init(
                    Cipher.DECRYPT_MODE,
                    new SecretKeySpec(encryptionKey, AES_ALGORITHM),
                    new GCMParameterSpec(AES_GCM_TAG_BITS, iv)
            );
            return PhoneNumber.from(new String(cipher.doFinal(encryptedPayload), StandardCharsets.UTF_8));
        } catch (GeneralSecurityException | IllegalArgumentException ex) {
            throw new SocialLoginException(
                    "IDENTITY_PHONE_RECOVERY_FAILED",
                    "Stored phone number could not be recovered.",
                    ex
            );
        }
    }

    private String hashPhoneNumber(PhoneNumber phoneNumber, String pepper) {
        String canonicalIdentity = "PHONE|" + phoneNumber.value() + "|" + pepper;
        try {
            MessageDigest digest = MessageDigest.getInstance(HASH_ALGORITHM);
            byte[] hash = digest.digest(canonicalIdentity.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 digest is not available.", ex);
        }
    }

    private String encryptPhoneNumber(String phoneNumber, byte[] encryptionKey) {
        byte[] iv = new byte[AES_GCM_IV_BYTES];
        secureRandom.nextBytes(iv);
        try {
            Cipher cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION);
            cipher.init(
                    Cipher.ENCRYPT_MODE,
                    new SecretKeySpec(encryptionKey, AES_ALGORITHM),
                    new GCMParameterSpec(AES_GCM_TAG_BITS, iv)
            );
            byte[] encryptedPayload = cipher.doFinal(phoneNumber.getBytes(StandardCharsets.UTF_8));
            byte[] storagePayload = ByteBuffer
                    .allocate(iv.length + encryptedPayload.length)
                    .put(iv)
                    .put(encryptedPayload)
                    .array();
            return Base64.getUrlEncoder().withoutPadding().encodeToString(storagePayload);
        } catch (GeneralSecurityException ex) {
            throw new SocialLoginException(
                    "IDENTITY_PRIVACY_CONFIGURATION_INVALID",
                    "Phone number encryption failed.",
                    ex
            );
        }
    }

    private byte[] resolveAesKey(String configuredKey) {
        byte[] base64Key = decodeBase64Key(configuredKey);
        if (isValidAesKeyLength(base64Key.length)) {
            return base64Key;
        }
        byte[] rawKeyBytes = configuredKey.getBytes(StandardCharsets.UTF_8);
        if (isValidAesKeyLength(rawKeyBytes.length)) {
            return rawKeyBytes;
        }
        return sha256(configuredKey);
    }

    private byte[] decodeBase64Key(String configuredKey) {
        try {
            return Base64.getDecoder().decode(configuredKey);
        } catch (IllegalArgumentException ex) {
            try {
                return Base64.getUrlDecoder().decode(configuredKey);
            } catch (IllegalArgumentException ignored) {
                return new byte[0];
            }
        }
    }

    private boolean isValidAesKeyLength(int keyLength) {
        return keyLength == AES_128_BYTES || keyLength == AES_192_BYTES || keyLength == AES_256_BYTES;
    }

    private byte[] sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance(HASH_ALGORITHM);
            return digest.digest(value.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 digest is not available.", ex);
        }
    }

    private String requireText(String value, String configName) {
        if (!StringUtils.hasText(value)) {
            throw new SocialLoginException(
                    "IDENTITY_PRIVACY_CONFIGURATION_MISSING",
                    configName + " is required to protect phone numbers."
            );
        }
        return value.trim();
    }
}
