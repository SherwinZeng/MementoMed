package com.sherwinzeng.mementomed.identity.domain.auth;

import java.util.Optional;

/**
 * Repository port for third-party account bindings.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface SocialAccountRepository {
    /**
     * Finds one social account binding by protected provider identity hash.
     *
     * @param provider social login provider
     * @param providerUserIdHash deterministic provider user identifier hash
     * @param sandbox whether the provider identity came from sandbox
     * @return social account binding when found
     */
    Optional<SocialAccount> findByProviderIdentityHash(
            SocialLoginProvider provider,
            String providerUserIdHash,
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
