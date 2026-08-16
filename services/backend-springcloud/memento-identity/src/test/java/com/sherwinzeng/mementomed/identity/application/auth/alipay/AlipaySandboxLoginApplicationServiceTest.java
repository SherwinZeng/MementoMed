package com.sherwinzeng.mementomed.identity.application.auth.alipay;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.time.Duration;

import org.junit.jupiter.api.Test;

import com.sherwinzeng.mementomed.identity.application.auth.FixedLoginTokenIssuer;
import com.sherwinzeng.mementomed.identity.application.auth.LoginTokenIssuer;
import com.sherwinzeng.mementomed.identity.application.auth.SocialIdentityProtector;
import com.sherwinzeng.mementomed.identity.application.auth.TestAuthenticatedSessionFactory;
import com.sherwinzeng.mementomed.identity.application.auth.binding.IssuedSocialBindingTicket;
import com.sherwinzeng.mementomed.identity.application.auth.binding.SocialBindingChallenge;
import com.sherwinzeng.mementomed.identity.application.auth.binding.SocialBindingTicketProperties;
import com.sherwinzeng.mementomed.identity.application.auth.binding.SocialBindingTicketStore;
import com.sherwinzeng.mementomed.identity.application.auth.social.VerifiedSocialLoginApplicationService;
import com.sherwinzeng.mementomed.identity.domain.auth.IdentityClientType;
import com.sherwinzeng.mementomed.identity.domain.auth.IssuedLoginTokens;
import com.sherwinzeng.mementomed.identity.domain.auth.ProtectedSocialIdentity;
import com.sherwinzeng.mementomed.identity.domain.auth.RefreshTokenRepository;
import com.sherwinzeng.mementomed.identity.domain.auth.RefreshTokenSession;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialAccount;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialAccountRepository;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginPrincipal;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginProvider;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginStatus;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUser;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUserRepository;
import com.sherwinzeng.mementomed.identity.domain.phone.PhoneCredential;
import com.sherwinzeng.mementomed.identity.domain.phone.PhoneCredentialRepository;

/**
 * Unit tests for Alipay sandbox login application orchestration.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class AlipaySandboxLoginApplicationServiceTest {
    /**
     * Ensures a first Alipay login requires phone binding without creating a duplicate local user.
     */
    @Test
    void loginShouldRequirePhoneBindingBeforeCreatingLocalIdentity() {
        AlipayOAuthGateway gateway = authorizationCode -> new SocialLoginPrincipal(
                SocialLoginProvider.ALIPAY,
                "2088721052419135",
                true,
                300L,
                300L
        );
        InMemoryIdentityUserRepository identityUserRepository = new InMemoryIdentityUserRepository();
        InMemorySocialAccountRepository socialAccountRepository = new InMemorySocialAccountRepository();
        InMemoryRefreshTokenRepository refreshTokenRepository = new InMemoryRefreshTokenRepository();
        SocialIdentityProtector socialIdentityProtector = principal -> new ProtectedSocialIdentity(
                "hashed-alipay-user-id",
                "encrypted-alipay-user-id"
        );
        InMemorySocialBindingTicketStore bindingTicketStore = new InMemorySocialBindingTicketStore();
        SocialBindingTicketProperties bindingProperties = new SocialBindingTicketProperties();
        LoginTokenIssuer loginTokenIssuer = new FixedLoginTokenIssuer();
        VerifiedSocialLoginApplicationService verifiedSocialLoginService = new VerifiedSocialLoginApplicationService(
                identityUserRepository,
                socialAccountRepository,
                TestAuthenticatedSessionFactory.create(loginTokenIssuer, refreshTokenRepository),
                socialIdentityProtector,
                new EmptyPhoneCredentialRepository(),
                bindingTicketStore,
                bindingProperties
        );
        AlipaySandboxLoginApplicationService service = new AlipaySandboxLoginApplicationService(
                gateway,
                verifiedSocialLoginService
        );

        AlipaySandboxLoginResult result = service.login(new AlipaySandboxLoginCommand(
                "auth-code",
                IdentityClientType.APP,
                "iphone-17-pro-max",
                "iPhone 17 Pro Max"
        ));

        assertThat(result.status()).isEqualTo(SocialLoginStatus.PHONE_BINDING_REQUIRED);
        assertThat(result.applicationTokenIssued()).isFalse();
        assertThat(result.newUser()).isFalse();
        assertThat(result.user()).isNull();
        assertThat(result.tokens()).isNull();
        assertThat(result.bindingTicket().token()).isEqualTo("binding-ticket");
        assertThat(result.principal().provider()).isEqualTo(SocialLoginProvider.ALIPAY);
        assertThat(result.principal().providerUserId()).isEqualTo("2088721052419135");
        assertThat(identityUserRepository.users).isEmpty();
        assertThat(socialAccountRepository.socialAccounts).isEmpty();
        assertThat(refreshTokenRepository.refreshTokenSessions).isEmpty();
        assertThat(bindingTicketStore.challenge.protectedIdentity().providerUserIdHash())
                .isEqualTo("hashed-alipay-user-id");
        assertThat(bindingTicketStore.challenge.deviceName()).isEqualTo("iPhone 17 Pro Max");
    }

    private static final class EmptyPhoneCredentialRepository implements PhoneCredentialRepository {
        @Override
        public Optional<PhoneCredential> findByPhoneNumberHash(String phoneNumberHash) {
            return Optional.empty();
        }

        @Override
        public Optional<PhoneCredential> findByUserId(Long userId) {
            return Optional.empty();
        }

        @Override
        public boolean existsByUserId(Long userId) {
            return false;
        }

        @Override
        public PhoneCredential save(PhoneCredential phoneCredential) {
            return phoneCredential;
        }
    }

    private static final class InMemorySocialBindingTicketStore implements SocialBindingTicketStore {
        private SocialBindingChallenge challenge;

        @Override
        public IssuedSocialBindingTicket issue(SocialBindingChallenge challenge, Duration ttl) {
            this.challenge = challenge;
            return new IssuedSocialBindingTicket("binding-ticket", ttl.toSeconds());
        }

        @Override
        public Optional<SocialBindingChallenge> find(String rawTicket) {
            return Optional.ofNullable(challenge);
        }

        @Override
        public Optional<SocialBindingChallenge> consume(String rawTicket) {
            SocialBindingChallenge current = challenge;
            challenge = null;
            return Optional.ofNullable(current);
        }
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
                    .filter(user -> user.publicUserId().equals(publicUserId))
                    .findFirst();
        }

        @Override
        public IdentityUser save(IdentityUser user) {
            IdentityUser savedUser = user.id() == null
                    ? new IdentityUser(
                            1L,
                            user.publicUserId(),
                            user.displayName(),
                            user.avatarUrl(),
                            user.accountStatus(),
                            user.registrationProvider(),
                            user.lastLoginAt()
                    )
                    : user;
            users.removeIf(existingUser -> existingUser.id().equals(savedUser.id()));
            users.add(savedUser);
            return savedUser;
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
        public List<SocialAccount> findByProviderAndSandbox(
                SocialLoginProvider provider,
                boolean sandbox
        ) {
            return socialAccounts.stream()
                    .filter(socialAccount -> socialAccount.provider() == provider)
                    .filter(socialAccount -> socialAccount.sandbox() == sandbox)
                    .toList();
        }

        @Override
        public List<SocialAccount> findByUserId(Long userId) {
            return socialAccounts.stream()
                    .filter(socialAccount -> socialAccount.userId().equals(userId))
                    .toList();
        }

        @Override
        public Optional<SocialAccount> findByUserIdAndProvider(Long userId, SocialLoginProvider provider) {
            return socialAccounts.stream()
                    .filter(socialAccount -> socialAccount.userId().equals(userId))
                    .filter(socialAccount -> socialAccount.provider() == provider)
                    .findFirst();
        }

        @Override
        public SocialAccount save(SocialAccount socialAccount) {
            SocialAccount savedSocialAccount = socialAccount.id() == null
                    ? new SocialAccount(
                            1L,
                            socialAccount.userId(),
                            socialAccount.provider(),
                            socialAccount.providerUserIdHash(),
                            socialAccount.providerUserIdEncrypted(),
                            socialAccount.providerOpenId(),
                            socialAccount.providerUnionId(),
                            socialAccount.providerDisplayName(),
                            socialAccount.providerAvatarUrl(),
                            socialAccount.sandbox(),
                            socialAccount.boundAt(),
                            socialAccount.lastLoginAt()
                    )
                    : socialAccount;
            socialAccounts.removeIf(existingSocialAccount -> existingSocialAccount.id().equals(savedSocialAccount.id()));
            socialAccounts.add(savedSocialAccount);
            return savedSocialAccount;
        }

        @Override
        public void deactivate(Long socialAccountId) {
            socialAccounts.removeIf(socialAccount -> socialAccount.id().equals(socialAccountId));
        }
    }

    private static final class InMemoryRefreshTokenRepository implements RefreshTokenRepository {
        private final List<RefreshTokenSession> refreshTokenSessions = new ArrayList<>();

        @Override
        public RefreshTokenSession save(RefreshTokenSession refreshTokenSession) {
            RefreshTokenSession savedRefreshTokenSession = new RefreshTokenSession(
                    1L,
                    refreshTokenSession.userId(),
                    refreshTokenSession.tokenId(),
                    refreshTokenSession.tokenFamilyId(),
                    refreshTokenSession.tokenHash(),
                    refreshTokenSession.loginProvider(),
                    refreshTokenSession.sandbox(),
                    refreshTokenSession.clientType(),
                    refreshTokenSession.deviceId(),
                    refreshTokenSession.deviceName(),
                    refreshTokenSession.issuedAt() == null ? Instant.now() : refreshTokenSession.issuedAt(),
                    refreshTokenSession.expiresAt(),
                    refreshTokenSession.lastUsedAt(),
                    refreshTokenSession.revokedAt(),
                    refreshTokenSession.revokeReason(),
                    refreshTokenSession.replacedByTokenId()
            );
            refreshTokenSessions.add(savedRefreshTokenSession);
            return savedRefreshTokenSession;
        }

        @Override
        public Optional<RefreshTokenSession> findByTokenHash(String tokenHash) {
            return refreshTokenSessions.stream()
                    .filter(session -> session.tokenHash().equals(tokenHash))
                    .findFirst();
        }

        @Override
        public boolean rotateActiveToken(String tokenHash, String replacementTokenId, Instant usedAt) {
            return false;
        }

        @Override
        public int revokeActiveTokenFamily(String tokenFamilyId, String revokeReason) {
            return 0;
        }

        @Override
        public boolean revokeByTokenHash(String tokenHash, String revokeReason) {
            return false;
        }

        @Override
        public int revokeActiveByUserIdAndDeviceId(Long userId, String deviceId, String revokeReason) {
            return 0;
        }
    }
}
