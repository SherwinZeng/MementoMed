package com.sherwinzeng.mementomed.identity.application.auth.dev;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.sherwinzeng.mementomed.identity.application.auth.FixedLoginTokenIssuer;
import com.sherwinzeng.mementomed.identity.application.auth.LoginTokenIssuer;
import com.sherwinzeng.mementomed.identity.application.auth.SocialLoginException;
import com.sherwinzeng.mementomed.identity.application.auth.TestAuthenticatedSessionFactory;
import com.sherwinzeng.mementomed.identity.domain.auth.IdentityClientType;
import com.sherwinzeng.mementomed.identity.domain.auth.IssuedLoginTokens;
import com.sherwinzeng.mementomed.identity.domain.auth.RefreshTokenRepository;
import com.sherwinzeng.mementomed.identity.domain.auth.RefreshTokenSession;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginProvider;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginStatus;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUser;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUserRepository;

/**
 * Unit tests for development login application orchestration.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class DevLoginApplicationServiceTest {
    /**
     * Ensures development login creates one local user and persists a refresh token session.
     */
    @Test
    void loginShouldCreateDevelopmentUserAndIssueMementoTokens() {
        InMemoryIdentityUserRepository identityUserRepository = new InMemoryIdentityUserRepository();
        InMemoryRefreshTokenRepository refreshTokenRepository = new InMemoryRefreshTokenRepository();
        DevLoginApplicationService service = createService(identityUserRepository, refreshTokenRepository, true);

        DevLoginResult result = service.login(new DevLoginCommand(
                IdentityClientType.APP,
                "ios-simulator",
                "iPhone 17 Pro Max"
        ));

        assertThat(result.status()).isEqualTo(SocialLoginStatus.APPLICATION_TOKEN_ISSUED);
        assertThat(result.applicationTokenIssued()).isTrue();
        assertThat(result.newUser()).isTrue();
        assertThat(result.principal().provider()).isEqualTo(SocialLoginProvider.DEV);
        assertThat(result.user().publicUserId()).isEqualTo("usr_dev_mingming");
        assertThat(result.tokens().accessToken()).isEqualTo("access-token");
        assertThat(identityUserRepository.users).hasSize(1);
        assertThat(refreshTokenRepository.refreshTokenSessions).hasSize(1);
        assertThat(refreshTokenRepository.refreshTokenSessions.get(0).deviceName())
                .isEqualTo("iPhone 17 Pro Max");
    }

    /**
     * Ensures repeated development login reuses the configured local user.
     */
    @Test
    void loginShouldReuseExistingDevelopmentUser() {
        InMemoryIdentityUserRepository identityUserRepository = new InMemoryIdentityUserRepository();
        InMemoryRefreshTokenRepository refreshTokenRepository = new InMemoryRefreshTokenRepository();
        DevLoginApplicationService service = createService(identityUserRepository, refreshTokenRepository, true);

        DevLoginResult firstResult = service.login(new DevLoginCommand(
                IdentityClientType.APP,
                "ios-simulator",
                "iPhone Simulator"
        ));
        DevLoginResult secondResult = service.login(new DevLoginCommand(
                IdentityClientType.APP,
                "ios-simulator",
                "iPhone Simulator"
        ));

        assertThat(firstResult.newUser()).isTrue();
        assertThat(secondResult.newUser()).isFalse();
        assertThat(firstResult.user().id()).isEqualTo(secondResult.user().id());
        assertThat(identityUserRepository.users).hasSize(1);
        assertThat(refreshTokenRepository.refreshTokenSessions).hasSize(2);
    }

    /**
     * Ensures development login cannot issue tokens when disabled by runtime configuration.
     */
    @Test
    void loginShouldRejectWhenDevelopmentLoginDisabled() {
        DevLoginApplicationService service = createService(
                new InMemoryIdentityUserRepository(),
                new InMemoryRefreshTokenRepository(),
                false
        );

        assertThatThrownBy(() -> service.login(new DevLoginCommand(IdentityClientType.APP, null, null)))
                .isInstanceOf(SocialLoginException.class)
                .hasMessageContaining("Development login is disabled");
    }

    private DevLoginApplicationService createService(
            IdentityUserRepository identityUserRepository,
            RefreshTokenRepository refreshTokenRepository,
            boolean enabled
    ) {
        LoginTokenIssuer loginTokenIssuer = new FixedLoginTokenIssuer();
        DevLoginProperties properties = new DevLoginProperties();
        properties.setEnabled(enabled);
        properties.setPublicUserId("usr_dev_mingming");
        properties.setDisplayName("Memento Med Dev Learner");
        return new DevLoginApplicationService(
                identityUserRepository,
                TestAuthenticatedSessionFactory.create(loginTokenIssuer, refreshTokenRepository),
                properties
        );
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
                            (long) users.size() + 1L,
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

    private static final class InMemoryRefreshTokenRepository implements RefreshTokenRepository {
        private final List<RefreshTokenSession> refreshTokenSessions = new ArrayList<>();

        @Override
        public RefreshTokenSession save(RefreshTokenSession refreshTokenSession) {
            RefreshTokenSession savedRefreshTokenSession = new RefreshTokenSession(
                    (long) refreshTokenSessions.size() + 1L,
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
