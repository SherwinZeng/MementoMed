package com.sherwinzeng.mementomed.identity.application.account;

import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sherwinzeng.mementomed.identity.domain.auth.SocialAccountRepository;
import com.sherwinzeng.mementomed.identity.domain.phone.PhoneCredentialRepository;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUser;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUserRepository;

/**
 * Application service for reading the current identity account profile.
 *
 * <p>The profile is loaded from persistence after token verification. This keeps login token
 * issuing separate from user profile presentation under the identity bounded context.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Service
public class IdentityAccountProfileApplicationService {
    private final IdentityUserRepository identityUserRepository;
    private final SocialAccountRepository socialAccountRepository;
    private final PhoneCredentialRepository phoneCredentialRepository;

    @Autowired
    public IdentityAccountProfileApplicationService(
            IdentityUserRepository identityUserRepository,
            SocialAccountRepository socialAccountRepository,
            PhoneCredentialRepository phoneCredentialRepository
    ) {
        this.identityUserRepository = Objects.requireNonNull(identityUserRepository, "identityUserRepository must not be null");
        this.socialAccountRepository = Objects.requireNonNull(socialAccountRepository, "socialAccountRepository must not be null");
        this.phoneCredentialRepository = Objects.requireNonNull(phoneCredentialRepository, "phoneCredentialRepository must not be null");
    }

    /**
     * Loads the current identity account profile by public user identifier.
     *
     * @param publicUserId public user identifier from the verified access token
     * @return current account profile
     */
    public IdentityAccountProfile getProfile(String publicUserId) {
        Objects.requireNonNull(publicUserId, "publicUserId must not be null");
        IdentityUser user = identityUserRepository.findByPublicUserId(publicUserId.trim())
                .orElseThrow(() -> new AccountProfileException(
                        "IDENTITY_ACCOUNT_PROFILE_NOT_FOUND",
                        "Memento Med account profile was not found."
                ));
        List<String> boundProviders = socialAccountRepository.findByUserId(user.id())
                .stream()
                .map(socialAccount -> socialAccount.provider().name())
                .distinct()
                .toList();
        return new IdentityAccountProfile(
                user.publicUserId(),
                user.displayName(),
                user.avatarUrl(),
                user.accountStatus().name(),
                user.registrationProvider(),
                user.lastLoginAt(),
                phoneCredentialRepository.existsByUserId(user.id()),
                false,
                boundProviders
        );
    }
}
