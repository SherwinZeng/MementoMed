package com.sherwinzeng.mementomed.identity.infrastructure.token;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Objects;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

import com.sherwinzeng.mementomed.identity.application.auth.LoginTokenIssuer;
import com.sherwinzeng.mementomed.identity.domain.auth.IdentityClientType;
import com.sherwinzeng.mementomed.identity.domain.auth.IssuedLoginTokens;
import com.sherwinzeng.mementomed.identity.domain.auth.RefreshTokenSession;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginProvider;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginPrincipal;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUser;

/**
 * Issues self-signed Memento Med JWT access tokens and opaque refresh tokens.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Component
public class JwtLoginTokenIssuer implements LoginTokenIssuer {
    private static final String TOKEN_TYPE_BEARER = "Bearer";
    private static final int REFRESH_SECRET_BYTES = 32;

    private final JwtEncoder jwtEncoder;
    private final IdentityTokenProperties properties;
    private final SecureRandom secureRandom = new SecureRandom();

    @Autowired
    public JwtLoginTokenIssuer(JwtEncoder jwtEncoder, IdentityTokenProperties properties) {
        this.jwtEncoder = Objects.requireNonNull(jwtEncoder, "jwtEncoder must not be null");
        this.properties = Objects.requireNonNull(properties, "properties must not be null");
    }

    /**
     * Issues an access token and refresh token for one authenticated local user.
     *
     * @param user local Memento Med user
     * @param principal verified third-party login principal
     * @param clientType client surface that requested login
     * @param issuedAt issuing time
     * @return issued login tokens
     */
    @Override
    public IssuedLoginTokens issue(
            IdentityUser user,
            SocialLoginPrincipal principal,
            IdentityClientType clientType,
            String deviceId,
            Instant issuedAt
    ) {
        Objects.requireNonNull(user, "user must not be null");
        Objects.requireNonNull(principal, "principal must not be null");
        Objects.requireNonNull(clientType, "clientType must not be null");
        Objects.requireNonNull(issuedAt, "issuedAt must not be null");

        return issueTokens(
                user,
                principal.provider(),
                principal.sandbox(),
                clientType,
                deviceId,
                issuedAt
        );
    }

    /**
     * Issues a rotated token pair while preserving the original login context.
     *
     * @param user local Memento Med user
     * @param refreshTokenSession active refresh token session being rotated
     * @param issuedAt issuing time
     * @return newly issued access and refresh tokens
     */
    @Override
    public IssuedLoginTokens renew(
            IdentityUser user,
            RefreshTokenSession refreshTokenSession,
            Instant issuedAt
    ) {
        Objects.requireNonNull(user, "user must not be null");
        Objects.requireNonNull(refreshTokenSession, "refreshTokenSession must not be null");
        Objects.requireNonNull(issuedAt, "issuedAt must not be null");
        return issueTokens(
                user,
                refreshTokenSession.loginProvider(),
                refreshTokenSession.sandbox(),
                refreshTokenSession.clientType(),
                refreshTokenSession.deviceId(),
                issuedAt
        );
    }

    private IssuedLoginTokens issueTokens(
            IdentityUser user,
            SocialLoginProvider loginProvider,
            boolean sandbox,
            IdentityClientType clientType,
            String deviceId,
            Instant issuedAt
    ) {
        Duration accessTokenTtl = clientType == IdentityClientType.ADMIN
                ? properties.getAdminAccessTokenTtl()
                : properties.getAccessTokenTtl();
        Instant accessTokenExpiresAt = issuedAt.plus(accessTokenTtl);
        Instant refreshTokenExpiresAt = issuedAt.plus(properties.getRefreshTokenTtl());
        String refreshTokenId = UUID.randomUUID().toString().replace("-", "");
        String accessToken = encodeAccessToken(
                user,
                loginProvider,
                sandbox,
                clientType,
                deviceId,
                refreshTokenId,
                issuedAt,
                accessTokenExpiresAt
        );
        String refreshToken = refreshTokenId + "." + randomUrlSafeSecret();
        String refreshTokenHash = sha256(refreshToken);

        return new IssuedLoginTokens(
                TOKEN_TYPE_BEARER,
                accessToken,
                refreshToken,
                refreshTokenId,
                refreshTokenHash,
                deviceId,
                accessTokenTtl.toSeconds(),
                properties.getRefreshTokenTtl().toSeconds(),
                issuedAt,
                accessTokenExpiresAt,
                refreshTokenExpiresAt
        );
    }

    private String encodeAccessToken(
            IdentityUser user,
            SocialLoginProvider loginProvider,
            boolean sandbox,
            IdentityClientType clientType,
            String deviceId,
            String refreshTokenId,
            Instant issuedAt,
            Instant expiresAt
    ) {
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(properties.getIssuer())
                .subject(user.publicUserId())
                .id(refreshTokenId)
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .claim("identity_user_id", String.valueOf(user.id()))
                .claim("public_user_id", user.publicUserId())
                .claim("session_id", refreshTokenId)
                .claim("display_name", user.displayName())
                .claim("login_provider", loginProvider.name())
                .claim("sandbox", sandbox)
                .claim("client_type", clientType.name())
                .claim("device_id", deviceId)
                .build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    private String randomUrlSafeSecret() {
        byte[] bytes = new byte[REFRESH_SECRET_BYTES];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String sha256(String token) {
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(messageDigest.digest(token.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 digest is not available.", ex);
        }
    }
}
