package com.sherwinzeng.mementomed.identity.application.auth.binding;

/**
 * Opaque one-time ticket returned after a new social identity is verified.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param token raw opaque ticket returned once to the client
 * @param expiresIn ticket lifetime in seconds
 */
public record IssuedSocialBindingTicket(String token, long expiresIn) {
}
