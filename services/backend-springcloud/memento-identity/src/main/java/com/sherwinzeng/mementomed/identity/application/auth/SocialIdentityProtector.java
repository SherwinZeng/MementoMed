package com.sherwinzeng.mementomed.identity.application.auth;

import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginPrincipal;
import com.sherwinzeng.mementomed.identity.domain.auth.ProtectedSocialIdentity;

/**
 * Application port for protecting third-party identity identifiers before persistence.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface SocialIdentityProtector {
    /**
     * Protects the provider user identifier in a verified social login principal.
     *
     * @param principal verified social login principal
     * @return protected provider identity
     */
    ProtectedSocialIdentity protect(SocialLoginPrincipal principal);
}
