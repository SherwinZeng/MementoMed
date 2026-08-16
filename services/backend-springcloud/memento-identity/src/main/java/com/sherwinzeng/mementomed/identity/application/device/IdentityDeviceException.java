package com.sherwinzeng.mementomed.identity.application.device;

/**
 * Stable application exception for identity device operations.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public class IdentityDeviceException extends RuntimeException {
    private final String code;
    private final String messageKey;

    public IdentityDeviceException(String code, String messageKey) {
        super(messageKey);
        this.code = code;
        this.messageKey = messageKey;
    }

    public String code() {
        return code;
    }

    public String messageKey() {
        return messageKey;
    }
}
