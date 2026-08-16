package com.sherwinzeng.mementomed.identity.infrastructure.apple;

/**
 * Security-relevant claims extracted from a verified Apple identity token.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param subject stable Apple user identifier scoped to the developer team
 */
public record VerifiedAppleIdentityToken(String subject) {
}
