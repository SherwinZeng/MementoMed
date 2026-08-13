package com.sherwinzeng.mementomed.identity.application.auth.phone;

import com.sherwinzeng.mementomed.identity.domain.auth.IdentityClientType;

/**
 * Command for exchanging a phone SMS code for Memento Med login tokens.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param phoneNumber phone number entered by the medical learner
 * @param verificationCode SMS verification code entered by the learner
 * @param clientType client surface that requested login
 * @param deviceId optional client device identifier
 * @param deviceName optional human-readable client device name
 */
public record PhoneSmsLoginCommand(
        String phoneNumber,
        String verificationCode,
        IdentityClientType clientType,
        String deviceId,
        String deviceName
) {
}
