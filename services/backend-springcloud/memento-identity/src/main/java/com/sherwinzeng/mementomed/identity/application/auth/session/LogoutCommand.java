package com.sherwinzeng.mementomed.identity.application.auth.session;

import java.util.Objects;

/**
 * Command for revoking a Memento Med refresh token during logout.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param refreshToken raw refresh token held by the current client session
 * @param logoutScope logout scope requested by the client
 */
public record LogoutCommand(String refreshToken, LogoutScope logoutScope) {
    /**
     * Creates a normalized logout command.
     *
     * @param refreshToken raw refresh token held by the current client session
     * @param logoutScope logout scope requested by the client
     */
    public LogoutCommand {
        Objects.requireNonNull(logoutScope, "logoutScope must not be null");
    }
}
