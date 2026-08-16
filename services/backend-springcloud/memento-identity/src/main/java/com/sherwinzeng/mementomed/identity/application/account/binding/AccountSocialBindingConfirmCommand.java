package com.sherwinzeng.mementomed.identity.application.account.binding;

/**
 * Command for confirming a provider binding with the current phone.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param bindingTicket authenticated account binding ticket
 * @param verificationCode SMS verification code
 */
public record AccountSocialBindingConfirmCommand(
        String bindingTicket,
        String verificationCode
) {
}
