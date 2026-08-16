package com.sherwinzeng.mementomed.identity.interfaces.rest.account.device;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Request for sending current-phone verification before trusting a device.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param slideVerified whether the local randomized slide challenge succeeded
 */
@Schema(description = "Trusted-device SMS verification request")
public record DeviceTrustSmsCodeRequest(
        @Schema(description = "Whether slide verification succeeded", example = "true")
        boolean slideVerified
) {
}
