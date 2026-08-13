package com.sherwinzeng.mementomed.identity.domain.auth;

import java.util.Locale;

/**
 * Client surfaces that can hold Memento Med login sessions.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public enum IdentityClientType {
    /**
     * Native Flutter app client.
     */
    APP,

    /**
     * Mobile or desktop H5 client.
     */
    H5,

    /**
     * Future desktop PC client.
     */
    PC,

    /**
     * Future internal administration client.
     */
    ADMIN;

    /**
     * Parses a nullable client type code, defaulting to app clients.
     *
     * @param code client type code
     * @return normalized client type
     */
    public static IdentityClientType fromNullable(String code) {
        if (code == null || code.isBlank()) {
            return APP;
        }
        return IdentityClientType.valueOf(code.trim().toUpperCase(Locale.ROOT));
    }
}
