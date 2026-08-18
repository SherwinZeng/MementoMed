package com.sherwinzeng.mementomed.identity.interfaces.rest.auth.phone;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

import com.sherwinzeng.mementomed.identity.application.auth.phone.PhoneSmsLoginCommand;
import com.sherwinzeng.mementomed.identity.domain.auth.IdentityClientType;

/**
 * Request body for phone SMS verification login.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param phoneNumber phone number entered by the learner
 * @param verificationCode SMS verification code received by the learner
 * @param clientType client surface that requested login
 * @param deviceId optional client device identifier
 * @param deviceName optional human-readable client device name
 */
@Schema(description = "Phone SMS verification login request")
public record PhoneSmsLoginRequest(
        @NotBlank
        @Schema(description = "Phone number entered by the learner", example = "13800138000")
        String phoneNumber,

        @NotBlank
        @Schema(description = "SMS verification code received by the learner", example = "123456")
        String verificationCode,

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
     * @return phone SMS login command
     */
    public PhoneSmsLoginCommand toCommand() {
        return new PhoneSmsLoginCommand(
                phoneNumber,
                verificationCode,
                IdentityClientType.fromPublicAuthentication(clientType),
                deviceId,
                deviceName
        );
    }
}
