package com.sherwinzeng.mementomed.identity.interfaces.rest.account.device;

import io.swagger.v3.oas.annotations.media.Schema;

import com.sherwinzeng.mementomed.identity.application.device.IdentityDeviceRevocationResult;

/**
 * Response after remotely revoking one account device.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Schema(description = "Remote device revocation result")
public record IdentityDeviceRevocationResponse(String deviceId, int refreshSessionsRevoked) {
    /** Converts the application result to a REST response. */
    public static IdentityDeviceRevocationResponse from(IdentityDeviceRevocationResult result) {
        return new IdentityDeviceRevocationResponse(result.deviceId(), result.refreshSessionsRevoked());
    }
}
