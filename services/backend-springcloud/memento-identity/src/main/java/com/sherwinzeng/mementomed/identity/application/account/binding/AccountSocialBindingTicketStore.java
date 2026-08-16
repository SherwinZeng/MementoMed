package com.sherwinzeng.mementomed.identity.application.account.binding;

import java.time.Duration;
import java.util.Optional;

/**
 * Persistence port for authenticated account social binding tickets.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface AccountSocialBindingTicketStore {
    /** Issues a one-time account binding ticket. */
    IssuedAccountSocialBindingTicket issue(AccountSocialBindingChallenge challenge, Duration ttl);

    /** Reads a ticket without consuming it before SMS verification. */
    Optional<AccountSocialBindingChallenge> find(String rawTicket);

    /** Atomically consumes a ticket before persistence changes. */
    Optional<AccountSocialBindingChallenge> consume(String rawTicket);
}
