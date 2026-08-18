package com.sherwinzeng.mementomed.identity.domain.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

/**
 * Verifies public authentication cannot self-select the administration client surface.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class IdentityClientTypeTest {
    /** Keeps ordinary medical learner clients available through public authentication. */
    @Test
    void fromPublicAuthenticationShouldAcceptOrdinaryClient() {
        assertThat(IdentityClientType.fromPublicAuthentication("APP"))
                .isEqualTo(IdentityClientType.APP);
    }

    /** Reserves administration sessions for the gateway-authorized endpoint. */
    @Test
    void fromPublicAuthenticationShouldRejectAdministrationClient() {
        assertThatThrownBy(() -> IdentityClientType.fromPublicAuthentication("ADMIN"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("gateway-authorized");
    }
}
