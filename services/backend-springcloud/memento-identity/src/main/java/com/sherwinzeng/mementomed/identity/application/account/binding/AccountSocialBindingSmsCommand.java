package com.sherwinzeng.mementomed.identity.application.account.binding;

/**
 * Command for sending current-phone verification during social account binding.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param bindingTicket authenticated account binding ticket
 * @param slideVerified whether mobile slide verification succeeded
 */
public record AccountSocialBindingSmsCommand(
        String bindingTicket,
        boolean slideVerified
) {
}
