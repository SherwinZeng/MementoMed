package com.sherwinzeng.mementomed.identity.infrastructure.alipay;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.request.AlipaySystemOauthTokenRequest;
import com.alipay.api.request.AlipayUserInfoShareRequest;
import com.alipay.api.response.AlipaySystemOauthTokenResponse;
import com.alipay.api.response.AlipayUserInfoShareResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.sherwinzeng.mementomed.identity.application.auth.alipay.AlipayOAuthGateway;
import com.sherwinzeng.mementomed.identity.application.auth.SocialLoginException;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginPrincipal;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginProvider;

/**
 * Alipay SDK adapter for exchanging authorization codes in the sandbox login flow.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Slf4j
@Component
public class AlipayOAuthGatewayAdapter implements AlipayOAuthGateway {
    private static final String GRANT_TYPE_AUTHORIZATION_CODE = "authorization_code";

    private final AlipayLoginProperties properties;
    private final AlipayPrivateKeyLoader privateKeyLoader;

    @Autowired
    public AlipayOAuthGatewayAdapter(
            AlipayLoginProperties properties,
            AlipayPrivateKeyLoader privateKeyLoader
    ) {
        this.properties = properties;
        this.privateKeyLoader = privateKeyLoader;
    }

    /**
     * Exchanges an Alipay authorization code for a verified Alipay user identity.
     *
     * @param authorizationCode authorization code returned by Alipay
     * @return verified Alipay identity principal
     */
    @Override
    public SocialLoginPrincipal exchangeAuthorizationCode(String authorizationCode) {
        validateConfiguration();
        AlipayClient alipayClient = buildAlipayClient();
        AlipaySystemOauthTokenRequest request = new AlipaySystemOauthTokenRequest();
        request.setGrantType(GRANT_TYPE_AUTHORIZATION_CODE);
        request.setCode(authorizationCode);

        AlipaySystemOauthTokenResponse response = executeTokenRequest(alipayClient, request);
        if (!response.isSuccess()) {
            String message = "Alipay sandbox authorization failed: code=%s, subCode=%s, subMessage=%s"
                    .formatted(response.getCode(), response.getSubCode(), response.getSubMsg());
            throw new SocialLoginException("ALIPAY_AUTHORIZATION_FAILED", message);
        }

        String providerUserId = response.getUserId();
        if (!StringUtils.hasText(providerUserId)) {
            throw new SocialLoginException(
                    "ALIPAY_IDENTITY_MISSING",
                    "Alipay sandbox response did not contain user_id."
            );
        }
        log.info("Alipay sandbox login verified for provider={}", SocialLoginProvider.ALIPAY);
        AlipayProfile profile = loadOptionalProfile(alipayClient, response.getAccessToken());
        return new SocialLoginPrincipal(
                SocialLoginProvider.ALIPAY,
                providerUserId,
                properties.isSandbox(),
                parseSeconds(response.getExpiresIn()),
                parseSeconds(response.getReExpiresIn()),
                profile.displayName(),
                profile.avatarUrl()
        );
    }

    private AlipayProfile loadOptionalProfile(AlipayClient alipayClient, String accessToken) {
        if (!StringUtils.hasText(accessToken)) {
            return AlipayProfile.empty();
        }
        try {
            AlipayUserInfoShareResponse response = alipayClient.execute(
                    new AlipayUserInfoShareRequest(),
                    accessToken
            );
            if (response == null || !response.isSuccess()) {
                log.info("Alipay profile information was not granted; account login will continue without profile data");
                return AlipayProfile.empty();
            }
            String displayName = StringUtils.hasText(response.getNickName())
                    ? response.getNickName()
                    : response.getDisplayName();
            return new AlipayProfile(displayName, response.getAvatar());
        } catch (AlipayApiException exception) {
            log.warn("Alipay profile lookup failed; account login will continue without profile data", exception);
            return AlipayProfile.empty();
        }
    }

    private AlipaySystemOauthTokenResponse executeTokenRequest(
            AlipayClient alipayClient,
            AlipaySystemOauthTokenRequest request
    ) {
        try {
            return alipayClient.execute(request);
        } catch (AlipayApiException ex) {
            throw new SocialLoginException(
                    "ALIPAY_GATEWAY_UNAVAILABLE",
                    "Failed to call Alipay sandbox OAuth token API.",
                    ex
            );
        }
    }

    private AlipayClient buildAlipayClient() {
        return new DefaultAlipayClient(
                requireText(properties.getGateway(), "ALIPAY_GATEWAY"),
                requireText(properties.getAppId(), "ALIPAY_APP_ID"),
                privateKeyLoader.loadPrivateKey(properties),
                requireText(properties.getFormat(), "ALIPAY_FORMAT"),
                requireText(properties.getCharset(), "ALIPAY_CHARSET"),
                normalizePublicKey(requireText(properties.getPublicKey(), "ALIPAY_PUBLIC_KEY")),
                requireText(properties.getSignType(), "ALIPAY_SIGN_TYPE")
        );
    }

    private void validateConfiguration() {
        if (!properties.isEnabled()) {
            throw new SocialLoginException("ALIPAY_LOGIN_DISABLED", "Alipay login is disabled.");
        }
    }

    private String requireText(String value, String configName) {
        if (!StringUtils.hasText(value)) {
            throw new SocialLoginException(
                    "ALIPAY_CONFIGURATION_MISSING",
                    configName + " is required for Alipay sandbox login."
            );
        }
        return value.trim();
    }

    private String normalizePublicKey(String rawKey) {
        return rawKey
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s+", "");
    }

    private long parseSeconds(String seconds) {
        if (!StringUtils.hasText(seconds)) {
            return 0L;
        }
        return Long.parseLong(seconds);
    }

    private record AlipayProfile(String displayName, String avatarUrl) {
        private static AlipayProfile empty() {
            return new AlipayProfile(null, null);
        }
    }
}
