package com.sherwinzeng.mementomed.identity.infrastructure.alipay;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/**
 * Unit tests for loading Alipay private keys from runtime configuration.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class AlipayPrivateKeyLoaderTest {
    /**
     * Ensures PEM text is converted into the one-line key format expected by the Alipay SDK.
     */
    @Test
    void loadPrivateKeyShouldNormalizePemTextFromRuntimeConfiguration() {
        AlipayLoginProperties properties = new AlipayLoginProperties();
        properties.setPrivateKey("""
                -----BEGIN PRIVATE KEY-----
                abc
                123
                -----END PRIVATE KEY-----
                """);
        AlipayPrivateKeyLoader loader = new AlipayPrivateKeyLoader();

        String privateKey = loader.loadPrivateKey(properties);

        assertThat(privateKey).isEqualTo("abc123");
    }
}
