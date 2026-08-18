package com.sherwinzeng.mementomed.identity.interfaces.rest.auth.dev;

import java.util.Locale;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import com.sherwinzeng.mementomed.identity.application.auth.dev.DevSocialLoginCommand;
import com.sherwinzeng.mementomed.identity.domain.auth.IdentityClientType;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginProvider;

/**
 * Request for simulating one external provider identity during development.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param provider external provider code
 * @param clientType client surface that requested login
 * @param deviceId optional client installation identifier
 * @param deviceName optional human-readable device name
 */
@Schema(description = "Development social login request")
public record DevSocialLoginRequest(
        @NotBlank
        @Pattern(regexp = "(?i)ALIPAY|WECHAT|APPLE|QQ")
        @Schema(
                description = "Simulated external provider",
                example = "ALIPAY",
                allowableValues = {"ALIPAY", "WECHAT", "APPLE", "QQ"}
        )
        String provider,

        @Schema(description = "Client type. Defaults to APP.", example = "APP")
        String clientType,

        @Schema(description = "Optional client installation identifier")
        String deviceId,

        @Schema(description = "Optional human-readable device name")
        String deviceName
) {
    /**
     * Converts this transport request into an application command.
     */
    public DevSocialLoginCommand toCommand() {
        return new DevSocialLoginCommand(
                SocialLoginProvider.valueOf(provider.trim().toUpperCase(Locale.ROOT)),
                IdentityClientType.fromPublicAuthentication(clientType),
                deviceId,
                deviceName
        );
    }
}
