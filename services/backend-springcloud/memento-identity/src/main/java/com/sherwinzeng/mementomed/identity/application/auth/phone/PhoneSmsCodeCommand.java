package com.sherwinzeng.mementomed.identity.application.auth.phone;

/**
 * Command for sending an SMS verification code after mobile slide verification.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param phoneNumber phone number entered by the medical learner
 * @param slideVerified whether the mobile slide verification succeeded
 */
public record PhoneSmsCodeCommand(
        String phoneNumber,
        boolean slideVerified
) {
}
