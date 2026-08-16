package com.sherwinzeng.mementomed.identity.infrastructure.apple;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import com.sherwinzeng.mementomed.identity.application.auth.SocialLoginException;

/**
 * Unit tests for Apple token endpoint failure classification.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class AppleTokenExchangeClientTest {
    /** Treats a rejected or already consumed authorization code as an authentication failure. */
    @Test
    void exchangeShouldClassifyInvalidGrantAsInvalidAuthorization() {
        AppleLoginProperties properties = properties();
        AppleClientSecretFactory clientSecretFactory = mock(AppleClientSecretFactory.class);
        when(clientSecretFactory.create(any())).thenReturn("signed-client-secret");
        RestClient.Builder restClientBuilder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(restClientBuilder).build();
        server.expect(requestTo(properties.getTokenEndpoint()))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"error\":\"invalid_grant\"}"));
        AppleTokenExchangeClient client = new AppleTokenExchangeClient(
                properties,
                clientSecretFactory,
                restClientBuilder,
                new ObjectMapper()
        );

        assertThatThrownBy(() -> client.exchange("expired-single-use-code"))
                .isInstanceOfSatisfying(SocialLoginException.class, exception ->
                        assertThat(exception.code()).isEqualTo("APPLE_AUTHORIZATION_INVALID")
                );
        server.verify();
    }

    /** Keeps Apple client identity errors separate from learner authorization failures. */
    @Test
    void exchangeShouldClassifyInvalidClientAsConfigurationFailure() {
        AppleLoginProperties properties = properties();
        AppleClientSecretFactory clientSecretFactory = mock(AppleClientSecretFactory.class);
        when(clientSecretFactory.create(any())).thenReturn("signed-client-secret");
        RestClient.Builder restClientBuilder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(restClientBuilder).build();
        server.expect(requestTo(properties.getTokenEndpoint()))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"error\":\"invalid_client\"}"));
        AppleTokenExchangeClient client = new AppleTokenExchangeClient(
                properties,
                clientSecretFactory,
                restClientBuilder,
                new ObjectMapper()
        );

        assertThatThrownBy(() -> client.exchange("single-use-code"))
                .isInstanceOfSatisfying(SocialLoginException.class, exception ->
                        assertThat(exception.code()).isEqualTo("APPLE_CONFIGURATION_INVALID")
                );
        server.verify();
    }

    private AppleLoginProperties properties() {
        AppleLoginProperties properties = new AppleLoginProperties();
        properties.setClientId("com.mingmingzeng.mementoMedApp");
        properties.setTokenEndpoint("https://appleid.apple.com/auth/token");
        return properties;
    }
}
