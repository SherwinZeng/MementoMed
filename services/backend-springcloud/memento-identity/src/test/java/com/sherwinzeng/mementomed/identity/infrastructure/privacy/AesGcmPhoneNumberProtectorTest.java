package com.sherwinzeng.mementomed.identity.infrastructure.privacy;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.sherwinzeng.mementomed.identity.domain.phone.PhoneNumber;
import com.sherwinzeng.mementomed.identity.domain.phone.ProtectedPhoneNumber;

/**
 * Unit tests for protected phone number recovery in internal identity workflows.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class AesGcmPhoneNumberProtectorTest {
    /** Ensures persisted encrypted phone data can be recovered with the configured key. */
    @Test
    void revealShouldRecoverProtectedPhoneNumber() {
        IdentityPrivacyProperties properties = new IdentityPrivacyProperties();
        properties.setProviderIdPepper("memento-med-test-pepper");
        properties.setProviderIdEncryptionKey("memento-med-test-phone-key-2026");
        AesGcmPhoneNumberProtector protector = new AesGcmPhoneNumberProtector(properties);
        PhoneNumber phoneNumber = PhoneNumber.from("13800138000");

        ProtectedPhoneNumber protectedPhoneNumber = protector.protect(phoneNumber);

        assertThat(protector.reveal(protectedPhoneNumber.phoneNumberEncrypted())).isEqualTo(phoneNumber);
        assertThat(phoneNumber.maskedNationalNumber()).isEqualTo("138****8000");
    }
}
