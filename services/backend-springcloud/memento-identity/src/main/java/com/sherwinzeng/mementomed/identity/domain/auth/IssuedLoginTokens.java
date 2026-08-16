package com.sherwinzeng.mementomed.identity.domain.auth;

import java.time.Instant;
import java.util.Objects;

/**
 * Memento Med access and refresh tokens issued after a verified login.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param tokenType token type used in HTTP Authorization headers
 * @param accessToken signed Memento Med access token
 * @param refreshToken raw refresh token returned to the client once
 * @param refreshTokenId refresh token identifier stored server-side
 * @param refreshTokenHash SHA-256 hash of the raw refresh token
 * @param deviceId public identity device identifier bound to this token pair
 * @param accessTokenExpiresIn access token lifetime in seconds
 * @param refreshTokenExpiresIn refresh token lifetime in seconds
 * @param issuedAt issuing time
 * @param accessTokenExpiresAt access token expiration time
 * @param refreshTokenExpiresAt refresh token expiration time
 */
public record IssuedLoginTokens(
        String tokenType,
        String accessToken,
        String refreshToken,
        String refreshTokenId,
        String refreshTokenHash,
        String deviceId,
        long accessTokenExpiresIn,
        long refreshTokenExpiresIn,
        Instant issuedAt,
        Instant accessTokenExpiresAt,
        Instant refreshTokenExpiresAt
) {
    /**
     * Creates normalized issued login tokens.
     *
     * @param tokenType token type used in HTTP Authorization headers
     * @param accessToken signed Memento Med access token
     * @param refreshToken raw refresh token returned to the client once
     * @param refreshTokenId refresh token identifier stored server-side
     * @param refreshTokenHash SHA-256 hash of the raw refresh token
     * @param accessTokenExpiresIn access token lifetime in seconds
     * @param refreshTokenExpiresIn refresh token lifetime in seconds
     * @param issuedAt issuing time
     * @param accessTokenExpiresAt access token expiration time
     * @param refreshTokenExpiresAt refresh token expiration time
     */
    public IssuedLoginTokens {
        Objects.requireNonNull(tokenType, "tokenType must not be null");
        Objects.requireNonNull(accessToken, "accessToken must not be null");
        Objects.requireNonNull(refreshToken, "refreshToken must not be null");
        Objects.requireNonNull(refreshTokenId, "refreshTokenId must not be null");
        Objects.requireNonNull(refreshTokenHash, "refreshTokenHash must not be null");
        Objects.requireNonNull(deviceId, "deviceId must not be null");
        Objects.requireNonNull(issuedAt, "issuedAt must not be null");
        Objects.requireNonNull(accessTokenExpiresAt, "accessTokenExpiresAt must not be null");
        Objects.requireNonNull(refreshTokenExpiresAt, "refreshTokenExpiresAt must not be null");
    }
}
