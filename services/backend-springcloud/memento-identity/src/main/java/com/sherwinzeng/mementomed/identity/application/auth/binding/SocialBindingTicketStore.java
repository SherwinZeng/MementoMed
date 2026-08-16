package com.sherwinzeng.mementomed.identity.application.auth.binding;

import java.time.Duration;
import java.util.Optional;

/**
 * Application port for issuing and consuming short-lived social binding tickets.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface SocialBindingTicketStore {
    /**
     * Issues an opaque ticket for a verified social identity.
     *
     * @param challenge verified social identity state
     * @param ttl ticket lifetime
     * @return client-visible opaque ticket
     */
    IssuedSocialBindingTicket issue(SocialBindingChallenge challenge, Duration ttl);

    /**
     * Reads a challenge without consuming it before an SMS code is sent.
     *
     * @param rawTicket opaque ticket supplied by the client
     * @return stored challenge when valid
     */
    Optional<SocialBindingChallenge> find(String rawTicket);

    /**
     * Atomically consumes a challenge before account binding is completed.
     *
     * @param rawTicket opaque ticket supplied by the client
     * @return consumed challenge when valid
     */
    Optional<SocialBindingChallenge> consume(String rawTicket);
}
