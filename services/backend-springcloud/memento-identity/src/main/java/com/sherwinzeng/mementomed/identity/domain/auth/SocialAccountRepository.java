package com.sherwinzeng.mementomed.identity.domain.auth;

import java.util.Optional;

/**
 * Repository port for third-party account bindings.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface SocialAccountRepository {
    /**
     * Finds one social account binding by provider identity.
     *
     * @param provider social login provider
     * @param providerUserId stable provider user identifier
     * @param sandbox whether the provider identity came from sandbox
     * @return social account binding when found
     */
    Optional<SocialAccount> findByProviderIdentity(
            SocialLoginProvider provider,
            String providerUserId,
            boolean sandbox
    );

    /**
     * Persists one social account binding.
     *
     * @param socialAccount social account binding
     * @return saved social account binding
     */
    SocialAccount save(SocialAccount socialAccount);
}
