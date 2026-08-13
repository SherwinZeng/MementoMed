package com.sherwinzeng.mementomed.identity.domain.user;

import java.time.Instant;
import java.util.Objects;

import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginPrincipal;

/**
 * Local Memento Med user identity used across app, H5, and future PC clients.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param id local user identifier
 * @param displayName user-facing display name
 * @param avatarUrl optional user avatar URL
 * @param accountStatus local account status
 * @param registrationProvider provider that created the local account
 * @param lastLoginAt latest successful application login time
 */
public record IdentityUser(
        Long id,
        String displayName,
        String avatarUrl,
        IdentityAccountStatus accountStatus,
        String registrationProvider,
        Instant lastLoginAt
) {
    /**
     * Creates a normalized local user identity.
     *
     * @param id local user identifier
     * @param displayName user-facing display name
     * @param avatarUrl optional user avatar URL
     * @param accountStatus local account status
     * @param registrationProvider provider that created the local account
     * @param lastLoginAt latest successful application login time
     */
    public IdentityUser {
        Objects.requireNonNull(displayName, "displayName must not be null");
        displayName = displayName.trim();
        if (displayName.isBlank()) {
            throw new IllegalArgumentException("displayName must not be blank");
        }
        Objects.requireNonNull(accountStatus, "accountStatus must not be null");
    }

    /**
     * Creates a first local account from a verified social login principal.
     *
     * @param principal verified third-party identity
     * @param loginTime login time
     * @return local identity user ready to persist
     */
    public static IdentityUser registerFrom(SocialLoginPrincipal principal, Instant loginTime) {
        Objects.requireNonNull(principal, "principal must not be null");
        Objects.requireNonNull(loginTime, "loginTime must not be null");
        return new IdentityUser(
                null,
                "Memento Med Learner",
                null,
                IdentityAccountStatus.ENABLED,
                principal.provider().name(),
                loginTime
        );
    }

    /**
     * Records a successful application login.
     *
     * @param loginTime login time
     * @return updated user identity
     */
    public IdentityUser markLoggedIn(Instant loginTime) {
        Objects.requireNonNull(loginTime, "loginTime must not be null");
        return new IdentityUser(
                id,
                displayName,
                avatarUrl,
                accountStatus,
                registrationProvider,
                loginTime
        );
    }
}
