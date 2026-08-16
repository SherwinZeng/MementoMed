package com.sherwinzeng.mementomed.identity.application.auth.session;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import java.time.Instant;
import java.util.Optional;

import com.sherwinzeng.mementomed.identity.domain.auth.RefreshTokenRepository;
import com.sherwinzeng.mementomed.identity.domain.auth.RefreshTokenSession;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for current-device logout token revocation.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class LogoutApplicationServiceTest {
    /**
     * Ensures logout revokes refresh tokens by hash without exposing raw token storage.
     */
    @Test
    void logoutShouldRevokeRefreshTokenByHash() {
        InMemoryRefreshTokenRepository refreshTokenRepository = new InMemoryRefreshTokenRepository();
        LogoutApplicationService service = new LogoutApplicationService(
                refreshTokenRepository,
                mock(ActiveAccessSessionRegistry.class)
        );

        LogoutResult result = service.logout(new LogoutCommand("refresh-token-value", LogoutScope.CURRENT_DEVICE));

        assertThat(result.logoutAccepted()).isTrue();
        assertThat(result.refreshTokenRevoked()).isTrue();
        assertThat(result.logoutScope()).isEqualTo(LogoutScope.CURRENT_DEVICE);
        assertThat(refreshTokenRepository.tokenHash)
                .isEqualTo("e65009f6e0ae9fc204adcb73a208f63c582b7839bde7fe836da36a3df6ae7a85");
        assertThat(refreshTokenRepository.revokeReason).isEqualTo("USER_LOGOUT");
    }

    /**
     * Ensures logout stays idempotent when the client has no refresh token.
     */
    @Test
    void logoutShouldAcceptBlankRefreshToken() {
        InMemoryRefreshTokenRepository refreshTokenRepository = new InMemoryRefreshTokenRepository();
        LogoutApplicationService service = new LogoutApplicationService(
                refreshTokenRepository,
                mock(ActiveAccessSessionRegistry.class)
        );

        LogoutResult result = service.logout(new LogoutCommand(" ", LogoutScope.CURRENT_DEVICE));

        assertThat(result.logoutAccepted()).isTrue();
        assertThat(result.refreshTokenRevoked()).isFalse();
        assertThat(refreshTokenRepository.called).isFalse();
    }

    private static class InMemoryRefreshTokenRepository implements RefreshTokenRepository {
        private boolean called;
        private String tokenHash;
        private String revokeReason;

        @Override
        public RefreshTokenSession save(RefreshTokenSession refreshTokenSession) {
            return refreshTokenSession;
        }

        @Override
        public Optional<RefreshTokenSession> findByTokenHash(String tokenHash) {
            return Optional.empty();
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
            this.called = true;
            this.tokenHash = tokenHash;
            this.revokeReason = revokeReason;
            return true;
        }

        @Override
        public int revokeActiveByUserIdAndDeviceId(Long userId, String deviceId, String revokeReason) {
            return 0;
        }
    }
}
