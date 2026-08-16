package com.sherwinzeng.mementomed.identity.application.auth.binding;

/**
 * Command for completing mandatory phone binding after first social login.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param bindingTicket opaque one-time social binding ticket
 * @param phoneNumber phone number entered by the learner
 * @param verificationCode SMS code sent with binding template 100004
 */
public record SocialPhoneBindingCommand(
        String bindingTicket,
        String phoneNumber,
        String verificationCode
) {
}
