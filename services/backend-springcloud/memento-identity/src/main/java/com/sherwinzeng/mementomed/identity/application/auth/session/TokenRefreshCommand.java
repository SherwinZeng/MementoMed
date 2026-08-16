package com.sherwinzeng.mementomed.identity.application.auth.session;

/**
 * Command for rotating one Memento Med refresh token.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param refreshToken raw refresh token held by the mobile client
 * @param deviceId optional installation identifier used for device binding
 */
public record TokenRefreshCommand(String refreshToken, String deviceId) {
}
