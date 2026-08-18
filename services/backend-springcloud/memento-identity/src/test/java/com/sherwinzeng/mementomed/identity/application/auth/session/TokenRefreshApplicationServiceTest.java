package com.sherwinzeng.mementomed.identity.application.auth.session;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.sherwinzeng.mementomed.identity.application.auth.LoginTokenIssuer;
import com.sherwinzeng.mementomed.identity.domain.auth.IdentityClientType;
import com.sherwinzeng.mementomed.identity.domain.auth.IssuedLoginTokens;
import com.sherwinzeng.mementomed.identity.domain.auth.RefreshTokenRepository;
import com.sherwinzeng.mementomed.identity.domain.auth.RefreshTokenSession;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginProvider;
import com.sherwinzeng.mementomed.identity.domain.device.IdentityDevice;
import com.sherwinzeng.mementomed.identity.domain.device.IdentityDeviceRepository;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityAccountStatus;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUser;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUserRepository;

/**
 * Unit tests for one-time refresh token rotation and replay protection.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class TokenRefreshApplicationServiceTest {
    private static final String RAW_REFRESH_TOKEN = "refresh-token-current";
    private static final String TOKEN_HASH = RefreshTokenDigest.sha256(RAW_REFRESH_TOKEN);

    /**
     * Ensures a valid refresh token is consumed once and replaced in the same family.
     */
    @Test
    void refreshShouldRotateTokenAndRetainSessionContext() {
        RefreshTokenRepository refreshTokenRepository = mock(RefreshTokenRepository.class);
        IdentityUserRepository identityUserRepository = mock(IdentityUserRepository.class);
        LoginTokenIssuer loginTokenIssuer = mock(LoginTokenIssuer.class);
        IdentityDeviceRepository identityDeviceRepository = mock(IdentityDeviceRepository.class);
        ActiveAccessSessionRegistry activeSessionRegistry = mock(ActiveAccessSessionRegistry.class);
        RefreshTokenSession currentSession = activeSession();
        IdentityUser user = enabledUser();
        IssuedLoginTokens replacementTokens = replacementTokens();
        when(refreshTokenRepository.findByTokenHash(TOKEN_HASH)).thenReturn(Optional.of(currentSession));
        when(identityUserRepository.findById(7L)).thenReturn(Optional.of(user));
        when(identityDeviceRepository.findByPublicDeviceId("ios-installation-1"))
                .thenReturn(Optional.of(activeDevice()));
        when(loginTokenIssuer.renew(eq(user), eq(currentSession), any(Instant.class)))
                .thenReturn(replacementTokens);
        when(refreshTokenRepository.rotateActiveToken(eq(TOKEN_HASH), eq("token-id-next"), any(Instant.class)))
                .thenReturn(true);
        TokenRefreshApplicationService service = new TokenRefreshApplicationService(
                refreshTokenRepository,
                identityUserRepository,
                loginTokenIssuer,
                identityDeviceRepository,
                activeSessionRegistry
        );

        TokenRefreshResult result = service.refresh(new TokenRefreshCommand(
                RAW_REFRESH_TOKEN,
                "ios-installation-1"
        ));

        assertThat(result.tokens()).isEqualTo(replacementTokens);
        ArgumentCaptor<RefreshTokenSession> sessionCaptor = ArgumentCaptor.forClass(RefreshTokenSession.class);
        verify(refreshTokenRepository).save(sessionCaptor.capture());
        RefreshTokenSession replacementSession = sessionCaptor.getValue();
        assertThat(replacementSession.tokenFamilyId()).isEqualTo("token-family-1");
        assertThat(replacementSession.loginProvider()).isEqualTo(SocialLoginProvider.ALIPAY);
        assertThat(replacementSession.deviceId()).isEqualTo("ios-installation-1");
        verify(activeSessionRegistry).activate(
                eq("token-id-next"),
                eq("ios-installation-1"),
                any(),
                any()
        );
    }

    /**
     * Ensures replaying a rotated token revokes every active replacement in its family.
     */
    @Test
    void refreshShouldRevokeTokenFamilyWhenRotatedTokenIsReplayed() {
        RefreshTokenRepository refreshTokenRepository = mock(RefreshTokenRepository.class);
        RefreshTokenSession replayedSession = new RefreshTokenSession(
                1L,
                7L,
                "token-id-current",
                "token-family-1",
                TOKEN_HASH,
                SocialLoginProvider.ALIPAY,
                true,
                IdentityClientType.APP,
                "ios-installation-1",
                "iPhone",
                Instant.now().minusSeconds(60L),
                Instant.now().plusSeconds(3600L),
                Instant.now().minusSeconds(10L),
                Instant.now().minusSeconds(10L),
                "ROTATED",
                "token-id-next"
        );
        when(refreshTokenRepository.findByTokenHash(TOKEN_HASH)).thenReturn(Optional.of(replayedSession));
        ActiveAccessSessionRegistry activeSessionRegistry = mock(ActiveAccessSessionRegistry.class);
        TokenRefreshApplicationService service = new TokenRefreshApplicationService(
                refreshTokenRepository,
                mock(IdentityUserRepository.class),
                mock(LoginTokenIssuer.class),
                mock(IdentityDeviceRepository.class),
                activeSessionRegistry
        );

        assertThatThrownBy(() -> service.refresh(new TokenRefreshCommand(
                RAW_REFRESH_TOKEN,
                "ios-installation-1"
        )))
                .isInstanceOfSatisfying(TokenRefreshException.class,
                        exception -> assertThat(exception.code()).isEqualTo("REFRESH_TOKEN_REUSED"));
        verify(refreshTokenRepository).revokeActiveTokenFamily(
                "token-family-1",
                "TOKEN_REUSE_DETECTED"
        );
        verify(activeSessionRegistry).revokeDevice("ios-installation-1");
    }

    /**
     * Ensures a token issued to one app installation cannot refresh another installation.
     */
    @Test
    void refreshShouldRejectDifferentDeviceId() {
        RefreshTokenRepository refreshTokenRepository = mock(RefreshTokenRepository.class);
        when(refreshTokenRepository.findByTokenHash(TOKEN_HASH)).thenReturn(Optional.of(activeSession()));
        TokenRefreshApplicationService service = new TokenRefreshApplicationService(
                refreshTokenRepository,
                mock(IdentityUserRepository.class),
                mock(LoginTokenIssuer.class),
                mock(IdentityDeviceRepository.class),
                mock(ActiveAccessSessionRegistry.class)
        );

        assertThatThrownBy(() -> service.refresh(new TokenRefreshCommand(
                RAW_REFRESH_TOKEN,
                "different-installation"
        )))
                .isInstanceOfSatisfying(TokenRefreshException.class,
                        exception -> assertThat(exception.code())
                                .isEqualTo("REFRESH_TOKEN_DEVICE_MISMATCH"));
    }

    /** Ensures administration sessions cannot bypass gateway credentials through token rotation. */
    @Test
    void refreshShouldRejectAdministrationSession() {
        RefreshTokenRepository refreshTokenRepository = mock(RefreshTokenRepository.class);
        RefreshTokenSession administrationSession = new RefreshTokenSession(
                1L,
                7L,
                "token-id-current",
                "token-family-1",
                TOKEN_HASH,
                SocialLoginProvider.DEV,
                true,
                IdentityClientType.ADMIN,
                "admin-workstation-1",
                "Admin Workstation",
                Instant.now().minusSeconds(60L),
                Instant.now().plusSeconds(3600L),
                null,
                null,
                null,
                null
        );
        when(refreshTokenRepository.findByTokenHash(TOKEN_HASH))
                .thenReturn(Optional.of(administrationSession));
        TokenRefreshApplicationService service = new TokenRefreshApplicationService(
                refreshTokenRepository,
                mock(IdentityUserRepository.class),
                mock(LoginTokenIssuer.class),
                mock(IdentityDeviceRepository.class),
                mock(ActiveAccessSessionRegistry.class)
        );

        assertThatThrownBy(() -> service.refresh(new TokenRefreshCommand(
                RAW_REFRESH_TOKEN,
                "admin-workstation-1"
        )))
                .isInstanceOfSatisfying(TokenRefreshException.class,
                        exception -> assertThat(exception.code())
                                .isEqualTo("ADMIN_REFRESH_GATEWAY_REQUIRED"));
    }

    private RefreshTokenSession activeSession() {
        return new RefreshTokenSession(
                1L,
                7L,
                "token-id-current",
                "token-family-1",
                TOKEN_HASH,
                SocialLoginProvider.ALIPAY,
                true,
                IdentityClientType.APP,
                "ios-installation-1",
                "iPhone",
                Instant.now().minusSeconds(60L),
                Instant.now().plusSeconds(3600L),
                null,
                null,
                null,
                null
        );
    }

    private IdentityUser enabledUser() {
        return new IdentityUser(
                7L,
                "usr_refresh_test",
                "Refresh Test Learner",
                null,
                IdentityAccountStatus.ENABLED,
                SocialLoginProvider.ALIPAY.name(),
                Instant.now()
        );
    }

    private IdentityDevice activeDevice() {
        return IdentityDevice.register(
                "ios-installation-1",
                7L,
                "protected-installation-id",
                "iPhone",
                IdentityClientType.APP.name(),
                Instant.now().minusSeconds(3600L)
        );
    }

    private IssuedLoginTokens replacementTokens() {
        Instant issuedAt = Instant.now();
        return new IssuedLoginTokens(
                "Bearer",
                "access-token-next",
                "refresh-token-next",
                "token-id-next",
                "token-hash-next",
                "ios-installation-1",
                7200L,
                2592000L,
                issuedAt,
                issuedAt.plusSeconds(7200L),
                issuedAt.plusSeconds(2592000L)
        );
    }
}
