package com.sherwinzeng.mementomed.identity.application.auth.session;

import com.sherwinzeng.mementomed.identity.domain.auth.IssuedLoginTokens;

/**
 * Result of a successful refresh token rotation.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param tokens newly issued Memento Med token pair
 */
public record TokenRefreshResult(IssuedLoginTokens tokens) {
}
