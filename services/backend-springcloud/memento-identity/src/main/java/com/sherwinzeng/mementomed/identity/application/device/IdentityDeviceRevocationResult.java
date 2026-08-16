package com.sherwinzeng.mementomed.identity.application.device;

/**
 * Result of remotely revoking one account device.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param deviceId revoked public device identifier
 * @param refreshSessionsRevoked number of persistent refresh sessions revoked
 */
public record IdentityDeviceRevocationResult(String deviceId, int refreshSessionsRevoked) {
}
