package com.sherwinzeng.mementomed.identity.interfaces.rest.account.device;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * Request for trusting the calling device with a current-phone SMS code.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param verificationCode current-phone verification code
 */
@Schema(description = "Trusted-device confirmation request")
public record DeviceTrustConfirmRequest(
        @NotBlank
        @Schema(description = "Current-phone SMS verification code", example = "123456")
        String verificationCode
) {
}
