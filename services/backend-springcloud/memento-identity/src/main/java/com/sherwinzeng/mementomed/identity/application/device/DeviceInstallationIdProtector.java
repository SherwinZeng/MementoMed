package com.sherwinzeng.mementomed.identity.application.device;

/**
 * Protects client installation identifiers before identity persistence.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface DeviceInstallationIdProtector {
    String protect(String installationId);
}
