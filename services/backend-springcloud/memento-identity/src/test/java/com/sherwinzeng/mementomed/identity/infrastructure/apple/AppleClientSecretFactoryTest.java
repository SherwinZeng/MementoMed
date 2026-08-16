package com.sherwinzeng.mementomed.identity.infrastructure.apple;

import static org.assertj.core.api.Assertions.assertThat;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.ECPublicKey;
import java.security.spec.ECGenParameterSpec;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;

import com.nimbusds.jose.crypto.ECDSAVerifier;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for Apple ES256 client-secret generation.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class AppleClientSecretFactoryTest {
    /** Ensures the generated client secret carries Apple-required claims and a valid signature. */
    @Test
    void createShouldProduceAppleCompatibleSignedClientSecret() throws Exception {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("EC");
        keyPairGenerator.initialize(new ECGenParameterSpec("secp256r1"));
        KeyPair keyPair = keyPairGenerator.generateKeyPair();
        AppleLoginProperties properties = propertiesFor(keyPair);
        AppleClientSecretFactory factory = new AppleClientSecretFactory(
                properties,
                new ApplePrivateKeyLoader(properties)
        );
        Instant issuedAt = Instant.parse("2026-08-16T00:00:00Z");

        SignedJWT clientSecret = SignedJWT.parse(factory.create(issuedAt));

        assertThat(clientSecret.getHeader().getKeyID()).isEqualTo("APPLEKEY01");
        assertThat(clientSecret.getJWTClaimsSet().getIssuer()).isEqualTo("TEAMID1234");
        assertThat(clientSecret.getJWTClaimsSet().getSubject()).isEqualTo("com.mingmingzeng.mementoMedApp");
        assertThat(clientSecret.getJWTClaimsSet().getAudience()).containsExactly("https://appleid.apple.com");
        assertThat(clientSecret.getJWTClaimsSet().getIssueTime()).isEqualTo(Date.from(issuedAt));
        assertThat(clientSecret.getJWTClaimsSet().getExpirationTime())
                .isEqualTo(Date.from(issuedAt.plus(Duration.ofDays(30))));
        assertThat(clientSecret.verify(new ECDSAVerifier((ECPublicKey) keyPair.getPublic()))).isTrue();
    }

    private AppleLoginProperties propertiesFor(KeyPair keyPair) {
        AppleLoginProperties properties = new AppleLoginProperties();
        properties.setClientId("com.mingmingzeng.mementoMedApp");
        properties.setTeamId("TEAMID1234");
        properties.setKeyId("APPLEKEY01");
        properties.setClientSecretTtl(Duration.ofDays(30));
        properties.setPrivateKey(pem(keyPair));
        return properties;
    }

    private String pem(KeyPair keyPair) {
        return "-----BEGIN PRIVATE KEY-----\n"
                + Base64.getMimeEncoder(64, new byte[]{'\n'}).encodeToString(keyPair.getPrivate().getEncoded())
                + "\n-----END PRIVATE KEY-----";
    }
}
