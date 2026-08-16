package com.sherwinzeng.mementomed.identity.domain.user;

import java.time.Instant;
import java.util.Objects;

import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginPrincipal;

/**
 * Local Memento Med user identity used across app, H5, and future PC clients.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param id local user identifier
 * @param publicUserId non-sequential identifier exposed to clients
 * @param displayName user-facing display name
 * @param avatarUrl optional user avatar URL
 * @param accountStatus local account status
 * @param registrationProvider provider that created the local account
 * @param lastLoginAt latest successful application login time
 */
public record IdentityUser(
        Long id,
        String publicUserId,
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
     * @param publicUserId non-sequential identifier exposed to clients
     * @param displayName user-facing display name
     * @param avatarUrl optional user avatar URL
     * @param accountStatus local account status
     * @param registrationProvider provider that created the local account
     * @param lastLoginAt latest successful application login time
     */
    public IdentityUser {
        Objects.requireNonNull(publicUserId, "publicUserId must not be null");
        publicUserId = publicUserId.trim();
        if (publicUserId.isBlank()) {
            throw new IllegalArgumentException("publicUserId must not be blank");
        }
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
     * @param publicUserId non-sequential identifier exposed to clients
     * @param loginTime login time
     * @return local identity user ready to persist
     */
    public static IdentityUser registerFrom(
            SocialLoginPrincipal principal,
            String publicUserId,
            Instant loginTime
    ) {
        Objects.requireNonNull(principal, "principal must not be null");
        Objects.requireNonNull(publicUserId, "publicUserId must not be null");
        Objects.requireNonNull(loginTime, "loginTime must not be null");
        return new IdentityUser(
                null,
                publicUserId,
                resolveInitialDisplayName(principal),
                null,
                IdentityAccountStatus.ENABLED,
                principal.provider().name(),
                loginTime
        );
    }

    private static String resolveInitialDisplayName(SocialLoginPrincipal principal) {
        String providerDisplayName = principal.providerDisplayName();
        if (providerDisplayName == null || providerDisplayName.isBlank()) {
            return "Memento Med Learner";
        }
        String normalized = providerDisplayName.trim();
        return normalized.length() <= 128 ? normalized : normalized.substring(0, 128);
    }

    /**
     * Creates a local development account without binding any external provider identity.
     *
     * @param publicUserId non-sequential identifier exposed to clients
     * @param displayName display name shown in development clients
     * @param loginTime login time
     * @return local development identity user ready to persist
     */
    public static IdentityUser registerDevelopmentUser(
            String publicUserId,
            String displayName,
            Instant loginTime
    ) {
        Objects.requireNonNull(publicUserId, "publicUserId must not be null");
        Objects.requireNonNull(displayName, "displayName must not be null");
        Objects.requireNonNull(loginTime, "loginTime must not be null");
        return new IdentityUser(
                null,
                publicUserId,
                displayName,
                null,
                IdentityAccountStatus.ENABLED,
                "DEV",
                loginTime
        );
    }

    /**
     * Creates a local account registered by verified phone number login.
     *
     * @param publicUserId non-sequential identifier exposed to clients
     * @param displayName display name shown to medical learners
     * @param loginTime login time
     * @return phone-registered identity user ready to persist
     */
    public static IdentityUser registerPhoneUser(
            String publicUserId,
            String displayName,
            Instant loginTime
    ) {
        Objects.requireNonNull(publicUserId, "publicUserId must not be null");
        Objects.requireNonNull(displayName, "displayName must not be null");
        Objects.requireNonNull(loginTime, "loginTime must not be null");
        return new IdentityUser(
                null,
                publicUserId,
                displayName,
                null,
                IdentityAccountStatus.ENABLED,
                "PHONE",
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
                publicUserId,
                displayName,
                avatarUrl,
                accountStatus,
                registrationProvider,
                loginTime
        );
    }

    /**
     * Replaces the user-managed account avatar.
     *
     * @param newAvatarUrl durable platform-managed avatar URL
     * @return identity user with the updated avatar
     */
    public IdentityUser changeAvatar(String newAvatarUrl) {
        Objects.requireNonNull(newAvatarUrl, "newAvatarUrl must not be null");
        String normalizedAvatarUrl = newAvatarUrl.trim();
        if (normalizedAvatarUrl.isBlank()) {
            throw new IllegalArgumentException("newAvatarUrl must not be blank");
        }
        return new IdentityUser(
                id,
                publicUserId,
                displayName,
                normalizedAvatarUrl,
                accountStatus,
                registrationProvider,
                lastLoginAt
        );
    }

    /**
     * Replaces the user-facing account nickname.
     *
     * @param newDisplayName nickname selected by the account owner
     * @return identity user with the updated display name
     */
    public IdentityUser changeDisplayName(String newDisplayName) {
        Objects.requireNonNull(newDisplayName, "newDisplayName must not be null");
        String normalizedDisplayName = newDisplayName.trim();
        if (normalizedDisplayName.isBlank() || normalizedDisplayName.length() > 40) {
            throw new IllegalArgumentException("displayName must contain between 1 and 40 characters");
        }
        return new IdentityUser(
                id,
                publicUserId,
                normalizedDisplayName,
                avatarUrl,
                accountStatus,
                registrationProvider,
                lastLoginAt
        );
    }
}
