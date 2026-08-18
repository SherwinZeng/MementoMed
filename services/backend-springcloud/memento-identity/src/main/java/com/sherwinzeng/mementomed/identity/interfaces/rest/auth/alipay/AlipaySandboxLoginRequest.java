package com.sherwinzeng.mementomed.identity.interfaces.rest.auth.alipay;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

import com.sherwinzeng.mementomed.identity.application.auth.alipay.AlipaySandboxLoginCommand;
import com.sherwinzeng.mementomed.identity.domain.auth.IdentityClientType;

/**
 * Request body for Alipay sandbox login verification.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param authorizationCode authorization code returned by Alipay
 * @param clientType client surface that requested login
 * @param deviceId optional client device identifier
 * @param deviceName optional human-readable client device name
 */
@Schema(description = "Alipay sandbox login request")
public record AlipaySandboxLoginRequest(
        @NotBlank
        @Schema(description = "Authorization code returned by Alipay SDK or OAuth callback", example = "202608136a519c59c3814218b09a488601e7")
        String authorizationCode,

        @Schema(description = "Public client type. Defaults to APP.", example = "APP", allowableValues = {"APP", "H5", "PC"})
        String clientType,

        @Schema(description = "Optional client device identifier", example = "ios-simulator-iphone-17-pro-max")
        String deviceId,

        @Schema(description = "Optional human-readable client device name", example = "iPhone 17 Pro Max")
        String deviceName
) {
    /**
     * Converts the REST request into an application command.
     *
     * @return Alipay sandbox login command
     */
    public AlipaySandboxLoginCommand toCommand() {
        return new AlipaySandboxLoginCommand(
                authorizationCode,
                IdentityClientType.fromPublicAuthentication(clientType),
                deviceId,
                deviceName
        );
    }
}
