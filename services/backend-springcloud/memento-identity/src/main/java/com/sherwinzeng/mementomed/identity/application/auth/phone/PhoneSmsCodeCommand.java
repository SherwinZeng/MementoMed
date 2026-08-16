package com.sherwinzeng.mementomed.identity.application.auth.phone;

/**
 * Command for sending an SMS verification code after mobile slide verification.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param phoneNumber phone number entered by the medical learner
 * @param slideVerified whether the mobile slide verification succeeded
 * @param purpose SMS verification business purpose
 * @param bindingTicket required one-time ticket for first social login phone binding
 */
public record PhoneSmsCodeCommand(
        String phoneNumber,
        boolean slideVerified,
        PhoneVerificationPurpose purpose,
        String bindingTicket
) {
    /**
     * Creates a backward-compatible ordinary phone login SMS command.
     *
     * @param phoneNumber phone number entered by the learner
     * @param slideVerified whether the mobile slide verification succeeded
     */
    public PhoneSmsCodeCommand(String phoneNumber, boolean slideVerified) {
        this(phoneNumber, slideVerified, PhoneVerificationPurpose.LOGIN, null);
    }
}
