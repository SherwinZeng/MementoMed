package com.sherwinzeng.mementomed.common.auth;

/**
 * Shared HTTP headers used to propagate the authenticated Memento Med user.
 *
 * <p>Business services should read these headers from trusted gateway traffic instead of parsing
 * access tokens directly. This keeps authentication concerns at the gateway boundary.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public final class MementoAuthHeaders {
    public static final String USER_ID = "X-Memento-User-Id";
    public static final String PUBLIC_USER_ID = "X-Memento-Public-User-Id";
    public static final String SESSION_ID = "X-Memento-Session-Id";
    public static final String DEVICE_ID = "X-Memento-Device-Id";
    public static final String CLIENT_TYPE = "X-Memento-Client-Type";
    public static final String LOGIN_PROVIDER = "X-Memento-Login-Provider";
    public static final String ADMIN_TOKEN_GATEWAY_GRANT = "X-Memento-Admin-Token-Gateway-Grant";

    private MementoAuthHeaders() {
    }
}
