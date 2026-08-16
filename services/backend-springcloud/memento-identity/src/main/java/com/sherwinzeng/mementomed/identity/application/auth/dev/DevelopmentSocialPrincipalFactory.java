package com.sherwinzeng.mementomed.identity.application.auth.dev;

import java.util.Locale;
import java.util.Objects;

import org.springframework.stereotype.Component;

import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginPrincipal;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginProvider;

/**
 * Creates deterministic provider identities for local social-login simulation.
 *
 * <p>Login and account binding must resolve the same simulated provider account. Keeping the
 * identifier policy in one factory prevents a bound development identity from being treated as a
 * first-time login on its next authentication attempt.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Component
public class DevelopmentSocialPrincipalFactory {
    private static final String PROVIDER_ID_PREFIX = "memento-med-dev-social-";

    /**
     * Creates the single deterministic development identity for a provider.
     *
     * @param provider simulated social login provider
     * @return stable sandbox provider principal shared by login and account binding
     */
    public SocialLoginPrincipal create(SocialLoginProvider provider) {
        Objects.requireNonNull(provider, "provider must not be null");
        String providerCode = provider.name().toLowerCase(Locale.ROOT);
        return new SocialLoginPrincipal(
                provider,
                PROVIDER_ID_PREFIX + providerCode,
                true,
                0L,
                0L,
                "Memento Med " + provider.name() + " Learner",
                null
        );
    }
}
