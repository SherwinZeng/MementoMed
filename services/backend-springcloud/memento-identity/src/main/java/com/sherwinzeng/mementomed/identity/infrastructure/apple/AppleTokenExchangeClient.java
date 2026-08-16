package com.sherwinzeng.mementomed.identity.infrastructure.apple;

import java.time.Instant;
import java.util.Objects;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import com.sherwinzeng.mementomed.identity.application.auth.SocialLoginException;

/**
 * Exchanges a single-use Apple authorization code from the identity service only.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Component
public class AppleTokenExchangeClient {
    private static final String AUTHORIZATION_CODE_GRANT = "authorization_code";

    private final AppleLoginProperties properties;
    private final AppleClientSecretFactory clientSecretFactory;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    @Autowired
    public AppleTokenExchangeClient(
            AppleLoginProperties properties,
            AppleClientSecretFactory clientSecretFactory,
            RestClient.Builder restClientBuilder,
            ObjectMapper objectMapper
    ) {
        this.properties = Objects.requireNonNull(properties, "properties must not be null");
        this.clientSecretFactory = Objects.requireNonNull(clientSecretFactory, "clientSecretFactory must not be null");
        this.restClient = Objects.requireNonNull(restClientBuilder, "restClientBuilder must not be null").build();
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper must not be null");
    }

    /** Exchanges one authorization code for Apple-signed token material. */
    public AppleTokenResponse exchange(String authorizationCode) {
        if (!StringUtils.hasText(authorizationCode)) {
            throw invalidAuthorization("Apple authorization code is required.", null);
        }
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("client_id", requireText(properties.getClientId(), "APPLE_CLIENT_ID"));
        form.add("client_secret", clientSecretFactory.create(Instant.now()));
        form.add("code", authorizationCode.trim());
        form.add("grant_type", AUTHORIZATION_CODE_GRANT);
        try {
            AppleTokenResponse response = restClient.post()
                    .uri(requireText(properties.getTokenEndpoint(), "APPLE_TOKEN_ENDPOINT"))
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(AppleTokenResponse.class);
            if (response == null || !StringUtils.hasText(response.idToken())) {
                throw invalidAuthorization("Apple token response did not contain an identity token.", null);
            }
            return response;
        } catch (SocialLoginException exception) {
            throw exception;
        } catch (RestClientResponseException exception) {
            throw mapTokenEndpointFailure(exception);
        } catch (RestClientException exception) {
            throw gatewayUnavailable(exception);
        }
    }

    private SocialLoginException mapTokenEndpointFailure(RestClientResponseException exception) {
        if (!exception.getStatusCode().is4xxClientError()) {
            return gatewayUnavailable(exception);
        }
        AppleTokenErrorResponse errorResponse = readErrorResponse(exception.getResponseBodyAsString());
        if (errorResponse != null
                && ("invalid_client".equals(errorResponse.error())
                || "unauthorized_client".equals(errorResponse.error()))) {
            return new SocialLoginException(
                    "APPLE_CONFIGURATION_INVALID",
                    "identity.auth.apple.configuration-invalid",
                    "Apple rejected the configured client identity.",
                    exception
            );
        }
        return invalidAuthorization("Apple rejected the authorization code.", exception);
    }

    private AppleTokenErrorResponse readErrorResponse(String responseBody) {
        if (!StringUtils.hasText(responseBody)) {
            return null;
        }
        try {
            return objectMapper.readValue(responseBody, AppleTokenErrorResponse.class);
        } catch (JsonProcessingException ignored) {
            return null;
        }
    }

    private SocialLoginException gatewayUnavailable(Throwable cause) {
        return new SocialLoginException(
                "APPLE_GATEWAY_UNAVAILABLE",
                "identity.auth.apple.gateway-unavailable",
                "Apple token exchange failed.",
                cause
        );
    }

    private String requireText(String value, String configName) {
        if (!StringUtils.hasText(value)) {
            throw new SocialLoginException(
                    "APPLE_CONFIGURATION_MISSING",
                    "identity.auth.apple.configuration-missing",
                    configName + " is required."
            );
        }
        return value.trim();
    }

    private SocialLoginException invalidAuthorization(String message, Throwable cause) {
        return new SocialLoginException(
                "APPLE_AUTHORIZATION_INVALID",
                "identity.auth.apple.authorization-invalid",
                message,
                cause
        );
    }

    private record AppleTokenErrorResponse(String error) {
    }
}
