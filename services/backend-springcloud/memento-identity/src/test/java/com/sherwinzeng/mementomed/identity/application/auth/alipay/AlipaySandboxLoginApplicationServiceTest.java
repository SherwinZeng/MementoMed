package com.sherwinzeng.mementomed.identity.application.auth.alipay;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.sherwinzeng.mementomed.identity.application.auth.LoginTokenIssuer;
import com.sherwinzeng.mementomed.identity.application.auth.SocialIdentityProtector;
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
import com.sherwinzeng.mementomed.identity.domain.user.PublicUserIdGenerator;

/**
 * Unit tests for Alipay sandbox login application orchestration.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class AlipaySandboxLoginApplicationServiceTest {
    /**
     * Ensures a first Alipay login creates local identity data and stores the refresh token hash.
     */
    @Test
    void loginShouldCreateUserBindSocialAccountAndIssueMementoTokens() {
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
        PublicUserIdGenerator publicUserIdGenerator = () -> "usr_test_public";
        LoginTokenIssuer loginTokenIssuer = (user, principal, clientType, issuedAt) -> new IssuedLoginTokens(
                "Bearer",
                "access-token",
                "refresh-token",
                "refresh-token-id",
                "refresh-token-hash",
                7200L,
                2592000L,
                issuedAt,
                issuedAt.plusSeconds(7200L),
                issuedAt.plusSeconds(2592000L)
        );
        AlipaySandboxLoginApplicationService service = new AlipaySandboxLoginApplicationService(
                gateway,
                identityUserRepository,
                socialAccountRepository,
                refreshTokenRepository,
                loginTokenIssuer,
                socialIdentityProtector,
                publicUserIdGenerator
        );

        AlipaySandboxLoginResult result = service.login(new AlipaySandboxLoginCommand(
                "auth-code",
                IdentityClientType.APP,
                "iphone-17-pro-max",
                "iPhone 17 Pro Max"
        ));

        assertThat(result.status()).isEqualTo(SocialLoginStatus.APPLICATION_TOKEN_ISSUED);
        assertThat(result.applicationTokenIssued()).isTrue();
        assertThat(result.newUser()).isTrue();
        assertThat(result.user().id()).isEqualTo(1L);
        assertThat(result.user().publicUserId()).isEqualTo("usr_test_public");
        assertThat(result.tokens().accessToken()).isEqualTo("access-token");
        assertThat(result.tokens().refreshToken()).isEqualTo("refresh-token");
        assertThat(result.principal().provider()).isEqualTo(SocialLoginProvider.ALIPAY);
        assertThat(result.principal().providerUserId()).isEqualTo("2088721052419135");
        assertThat(identityUserRepository.users).hasSize(1);
        assertThat(socialAccountRepository.socialAccounts).hasSize(1);
        assertThat(socialAccountRepository.socialAccounts.get(0).providerUserIdHash())
                .isEqualTo("hashed-alipay-user-id");
        assertThat(socialAccountRepository.socialAccounts.get(0).providerUserIdEncrypted())
                .isEqualTo("encrypted-alipay-user-id");
        assertThat(refreshTokenRepository.refreshTokenSessions).hasSize(1);
        assertThat(refreshTokenRepository.refreshTokenSessions.get(0).tokenHash())
                .isEqualTo("refresh-token-hash");
        assertThat(refreshTokenRepository.refreshTokenSessions.get(0).deviceName())
                .isEqualTo("iPhone 17 Pro Max");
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
        public List<SocialAccount> findByUserId(Long userId) {
            return socialAccounts.stream()
                    .filter(socialAccount -> socialAccount.userId().equals(userId))
                    .toList();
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
    }

    private static final class InMemoryRefreshTokenRepository implements RefreshTokenRepository {
        private final List<RefreshTokenSession> refreshTokenSessions = new ArrayList<>();

        @Override
        public RefreshTokenSession save(RefreshTokenSession refreshTokenSession) {
            RefreshTokenSession savedRefreshTokenSession = new RefreshTokenSession(
                    1L,
                    refreshTokenSession.userId(),
                    refreshTokenSession.tokenId(),
                    refreshTokenSession.tokenHash(),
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
        public boolean revokeByTokenHash(String tokenHash, String revokeReason) {
            return false;
        }
    }
}
