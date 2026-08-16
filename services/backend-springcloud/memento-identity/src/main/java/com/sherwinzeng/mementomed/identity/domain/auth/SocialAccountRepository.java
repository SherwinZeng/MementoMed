package com.sherwinzeng.mementomed.identity.domain.auth;

import java.util.List;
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
     * Finds active social bindings for one provider environment.
     *
     * <p>This lookup supports deterministic development-identity migration. Production login
     * still resolves accounts exclusively by the protected provider identity hash.</p>
     *
     * @param provider social login provider
     * @param sandbox whether the provider identity came from sandbox
     * @return active bindings in the selected provider environment
     */
    List<SocialAccount> findByProviderAndSandbox(
            SocialLoginProvider provider,
            boolean sandbox
    );

    /**
     * Finds active social account bindings owned by one local user.
     *
     * @param userId local Memento Med user identifier
     * @return social account bindings for the user
     */
    List<SocialAccount> findByUserId(Long userId);

    /**
     * Finds the active binding for one user and social provider.
     *
     * @param userId local Memento Med user identifier
     * @param provider social login provider
     * @return active provider binding when found
     */
    Optional<SocialAccount> findByUserIdAndProvider(Long userId, SocialLoginProvider provider);

    /**
     * Persists one social account binding.
     *
     * @param socialAccount social account binding
     * @return saved social account binding
     */
    SocialAccount save(SocialAccount socialAccount);

    /**
     * Logically deactivates an obsolete social account binding.
     *
     * @param socialAccountId binding identifier
     */
    void deactivate(Long socialAccountId);
}
