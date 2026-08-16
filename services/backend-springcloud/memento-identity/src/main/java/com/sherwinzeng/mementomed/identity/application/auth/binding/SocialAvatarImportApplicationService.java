package com.sherwinzeng.mementomed.identity.application.auth.binding;

import java.io.ByteArrayInputStream;
import java.util.Objects;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.sherwinzeng.mementomed.identity.application.account.IdentityAccountAvatarApplicationService;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUser;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUserRepository;

/**
 * Imports a first provider avatar into platform-managed OSS without blocking authentication on failure.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Slf4j
@Service
public class SocialAvatarImportApplicationService {
    private final SocialAvatarContentFetcher avatarContentFetcher;
    private final IdentityAccountAvatarApplicationService accountAvatarApplicationService;
    private final IdentityUserRepository identityUserRepository;

    @Autowired
    public SocialAvatarImportApplicationService(
            SocialAvatarContentFetcher avatarContentFetcher,
            IdentityAccountAvatarApplicationService accountAvatarApplicationService,
            IdentityUserRepository identityUserRepository
    ) {
        this.avatarContentFetcher = Objects.requireNonNull(avatarContentFetcher, "avatarContentFetcher must not be null");
        this.accountAvatarApplicationService = Objects.requireNonNull(
                accountAvatarApplicationService,
                "accountAvatarApplicationService must not be null"
        );
        this.identityUserRepository = Objects.requireNonNull(identityUserRepository, "identityUserRepository must not be null");
    }

    /**
     * Imports the provider avatar only while the canonical user has no platform-managed avatar.
     *
     * @param user canonical identity user
     * @param providerAvatarUrl provider profile avatar source URL
     * @return current user after an optional successful import
     */
    public IdentityUser importIfAbsent(IdentityUser user, String providerAvatarUrl) {
        Objects.requireNonNull(user, "user must not be null");
        if (StringUtils.hasText(user.avatarUrl()) || !StringUtils.hasText(providerAvatarUrl)) {
            return user;
        }
        try {
            return avatarContentFetcher.fetch(providerAvatarUrl)
                    .map(content -> importAvatar(user, content))
                    .orElse(user);
        } catch (RuntimeException exception) {
            log.warn(
                    "Provider avatar import skipped after social account binding, publicUserId={}, providerUrlHostOnly={}",
                    user.publicUserId(),
                    safeHost(providerAvatarUrl),
                    exception
            );
            return user;
        }
    }

    private IdentityUser importAvatar(IdentityUser user, byte[] content) {
        accountAvatarApplicationService.uploadAvatar(
                user.publicUserId(),
                new ByteArrayInputStream(content),
                content.length
        );
        return identityUserRepository.findById(user.id()).orElse(user);
    }

    private String safeHost(String sourceUrl) {
        try {
            return java.net.URI.create(sourceUrl).getHost();
        } catch (RuntimeException exception) {
            return "invalid";
        }
    }
}
