package com.sherwinzeng.mementomed.identity.application.account;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.sherwinzeng.mementomed.identity.domain.auth.SocialAccount;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialAccountRepository;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginProvider;
import com.sherwinzeng.mementomed.identity.domain.phone.PhoneCredential;
import com.sherwinzeng.mementomed.identity.domain.phone.PhoneCredentialRepository;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityAccountStatus;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUser;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUserRepository;

/**
 * Unit tests for identity account profile queries.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class IdentityAccountProfileApplicationServiceTest {
    /**
     * Ensures the current account profile is loaded from identity persistence instead of token claims.
     */
    @Test
    void getProfileShouldReturnPersistedIdentityUserAndBoundProviders() {
        Instant loginAt = Instant.parse("2026-08-13T04:30:00Z");
        InMemoryIdentityUserRepository identityUserRepository = new InMemoryIdentityUserRepository();
        identityUserRepository.save(new IdentityUser(
                7L,
                "usr_profile_001",
                "Mingming Clinical Learner",
                "https://cdn.mingmingzeng.com/avatar.png",
                IdentityAccountStatus.ENABLED,
                "ALIPAY",
                loginAt
        ));
        InMemorySocialAccountRepository socialAccountRepository = new InMemorySocialAccountRepository();
        socialAccountRepository.save(new SocialAccount(
                1L,
                7L,
                SocialLoginProvider.ALIPAY,
                "hash-alipay",
                "encrypted-alipay",
                null,
                null,
                null,
                null,
                true,
                loginAt,
                loginAt
        ));
        InMemoryPhoneCredentialRepository phoneCredentialRepository = new InMemoryPhoneCredentialRepository();
        phoneCredentialRepository.save(new PhoneCredential(
                3L,
                7L,
                "phone-hash",
                "phone-encrypted",
                true,
                loginAt,
                loginAt
        ));
        IdentityAccountProfileApplicationService service = new IdentityAccountProfileApplicationService(
                identityUserRepository,
                socialAccountRepository,
                phoneCredentialRepository
        );

        IdentityAccountProfile profile = service.getProfile(" usr_profile_001 ");

        assertThat(profile.publicUserId()).isEqualTo("usr_profile_001");
        assertThat(profile.displayName()).isEqualTo("Mingming Clinical Learner");
        assertThat(profile.avatarUrl()).isEqualTo("https://cdn.mingmingzeng.com/avatar.png");
        assertThat(profile.accountStatus()).isEqualTo("ENABLED");
        assertThat(profile.registrationProvider()).isEqualTo("ALIPAY");
        assertThat(profile.lastLoginAt()).isEqualTo(loginAt);
        assertThat(profile.phoneBound()).isTrue();
        assertThat(profile.trustedDeviceEnabled()).isFalse();
        assertThat(profile.boundProviders()).containsExactly("ALIPAY");
    }

    /**
     * Ensures missing local identity data is translated to a stable application exception.
     */
    @Test
    void getProfileShouldRejectUnknownPublicUserId() {
        IdentityAccountProfileApplicationService service = new IdentityAccountProfileApplicationService(
                new InMemoryIdentityUserRepository(),
                new InMemorySocialAccountRepository(),
                new InMemoryPhoneCredentialRepository()
        );

        assertThatThrownBy(() -> service.getProfile("usr_missing"))
                .isInstanceOf(AccountProfileException.class)
                .hasMessageContaining("profile was not found");
    }

    private static final class InMemoryIdentityUserRepository implements IdentityUserRepository {
        private final List<IdentityUser> users = new ArrayList<>();

        @Override
        public Optional<IdentityUser> findById(Long userId) {
            return users.stream()
                    .filter(user -> user.id().equals(userId))
                    .findFirst();
        }

        @Override
        public Optional<IdentityUser> findByPublicUserId(String publicUserId) {
            return users.stream()
                    .filter(user -> user.publicUserId().equals(publicUserId.trim()))
                    .findFirst();
        }

        @Override
        public IdentityUser save(IdentityUser user) {
            users.removeIf(existingUser -> existingUser.id().equals(user.id()));
            users.add(user);
            return user;
        }
    }

    private static final class InMemorySocialAccountRepository implements SocialAccountRepository {
        private final List<SocialAccount> socialAccounts = new ArrayList<>();

        @Override
        public Optional<SocialAccount> findByProviderIdentityHash(
                SocialLoginProvider provider,
                String providerUserIdHash,
                boolean sandbox
        ) {
            return socialAccounts.stream()
                    .filter(socialAccount -> socialAccount.provider() == provider)
                    .filter(socialAccount -> socialAccount.providerUserIdHash().equals(providerUserIdHash))
                    .filter(socialAccount -> socialAccount.sandbox() == sandbox)
                    .findFirst();
        }

        @Override
        public List<SocialAccount> findByUserId(Long userId) {
            return socialAccounts.stream()
                    .filter(socialAccount -> socialAccount.userId().equals(userId))
                    .toList();
        }

        @Override
        public SocialAccount save(SocialAccount socialAccount) {
            socialAccounts.removeIf(existingSocialAccount -> existingSocialAccount.id().equals(socialAccount.id()));
            socialAccounts.add(socialAccount);
            return socialAccount;
        }
    }

    private static final class InMemoryPhoneCredentialRepository implements PhoneCredentialRepository {
        private final List<PhoneCredential> phoneCredentials = new ArrayList<>();

        @Override
        public Optional<PhoneCredential> findByPhoneNumberHash(String phoneNumberHash) {
            return phoneCredentials.stream()
                    .filter(phoneCredential -> phoneCredential.phoneNumberHash().equals(phoneNumberHash))
                    .findFirst();
        }

        @Override
        public boolean existsByUserId(Long userId) {
            return phoneCredentials.stream()
                    .anyMatch(phoneCredential -> phoneCredential.userId().equals(userId) && phoneCredential.verified());
        }

        @Override
        public PhoneCredential save(PhoneCredential phoneCredential) {
            phoneCredentials.removeIf(existingPhoneCredential -> existingPhoneCredential.id().equals(phoneCredential.id()));
            phoneCredentials.add(phoneCredential);
            return phoneCredential;
        }
    }
}
