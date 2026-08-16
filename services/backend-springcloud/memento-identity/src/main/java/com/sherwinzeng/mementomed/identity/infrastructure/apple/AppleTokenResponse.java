package com.sherwinzeng.mementomed.identity.infrastructure.apple;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Token response returned by Apple's authorization-code exchange endpoint.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param accessToken short-lived provider access token
 * @param expiresIn access-token lifetime in seconds
 * @param idToken signed provider identity token
 * @param refreshToken provider refresh token returned for first exchange
 * @param tokenType provider token type
 */
public record AppleTokenResponse(
        @JsonProperty("access_token") String accessToken,
        @JsonProperty("expires_in") long expiresIn,
        @JsonProperty("id_token") String idToken,
        @JsonProperty("refresh_token") String refreshToken,
        @JsonProperty("token_type") String tokenType
) {
}
