import 'dart:async';

import '../domain/entities/login_session_snapshot.dart';
import '../domain/login_session_storage.dart';
import '../infrastructure/identity_auth_api_client.dart';
import '../infrastructure/secure_login_session_storage.dart';

/// Provides login session information for authentication account screens.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class LoginSessionService {
  LoginSessionService({
    IdentityAuthApiClient? identityAuthApiClient,
    LoginSessionStorage? loginSessionStorage,
  }) : _identityAuthApiClient =
           identityAuthApiClient ?? IdentityAuthApiClient(),
       _loginSessionStorage =
           loginSessionStorage ?? SecureLoginSessionStorage();

  final IdentityAuthApiClient _identityAuthApiClient;
  final LoginSessionStorage _loginSessionStorage;

  /// Loads the current local login session snapshot.
  ///
  /// @return login session snapshot prepared for presentation
  Future<LoginSessionSnapshot> loadCurrentSession() async {
    final cachedSession = await _readCachedSession();
    if (cachedSession == null || !_canRestore(cachedSession)) {
      await _clearCachedSession();
      return LoginSessionSnapshot.unauthenticated();
    }
    return cachedSession.copyWith(
      accessTokenStatus:
          cachedSession.accessTokenExpiresAt.isAfter(DateTime.now())
          ? 'ACTIVE'
          : 'EXPIRED',
      refreshTokenStatus:
          cachedSession.refreshTokenExpiresAt.isAfter(DateTime.now())
          ? 'ACTIVE'
          : 'EXPIRED',
    );
  }

  /// Exchanges an Alipay sandbox authorization code for a local login session.
  ///
  /// @param authorizationCode authorization code returned by Alipay SDK
  /// @return authenticated login session snapshot
  Future<LoginSessionSnapshot> loginWithAlipaySandboxCode(
    String authorizationCode,
  ) async {
    final payload = await _identityAuthApiClient.loginWithAlipaySandboxCode(
      authorizationCode: authorizationCode,
      deviceId: 'memento-med-mobile-dev',
      deviceName: 'Memento Med mobile client',
    );
    final session = await _toSessionSnapshot(
      payload,
      backendEndpoint: 'POST /api/v1/identity/auth/alipay/sandbox-login',
    );
    await _writeCachedSession(session);
    return session;
  }

  /// Issues a development login session for simulator integration.
  ///
  /// @return authenticated login session snapshot
  Future<LoginSessionSnapshot> loginWithDevelopmentAccount({
    required String displayProvider,
  }) async {
    final payload = await _identityAuthApiClient.loginWithDevelopmentAccount(
      deviceId: 'memento-med-mobile-dev',
      deviceName: 'Memento Med mobile client',
    );
    final session = await _toSessionSnapshot(
      payload,
      backendEndpoint: 'POST /api/v1/identity/auth/dev-login',
      displayProvider: displayProvider,
    );
    await _writeCachedSession(session);
    return session;
  }

  /// Requests a phone SMS verification code after mobile slide verification.
  ///
  /// @param phoneNumber phone number entered by the learner
  /// @return SMS verification code send payload
  Future<PhoneSmsCodePayload> sendPhoneSmsCode(String phoneNumber) {
    return _identityAuthApiClient.sendPhoneSmsCode(
      phoneNumber: phoneNumber,
      slideVerified: true,
    );
  }

  /// Exchanges a phone SMS code for a local login session.
  ///
  /// @param phoneNumber phone number entered by the learner
  /// @param verificationCode SMS verification code received by the learner
  /// @param displayProvider localized provider label shown in the app
  /// @return authenticated login session snapshot
  Future<LoginSessionSnapshot> loginWithPhoneSmsCode({
    required String phoneNumber,
    required String verificationCode,
    required String displayProvider,
  }) async {
    final payload = await _identityAuthApiClient.loginWithPhoneSmsCode(
      phoneNumber: phoneNumber,
      verificationCode: verificationCode,
      deviceId: 'memento-med-mobile-dev',
      deviceName: 'Memento Med mobile client',
    );
    final session = await _toSessionSnapshot(
      payload,
      backendEndpoint: 'POST /api/v1/identity/auth/phone/login',
      displayProvider: displayProvider,
    );
    await _writeCachedSession(session);
    return session;
  }

  Future<LoginSessionSnapshot> _toSessionSnapshot(
    IdentityLoginPayload payload, {
    required String backendEndpoint,
    String? displayProvider,
  }) async {
    final profile = await _loadProfileOrFallback(payload);
    final loginAt = (profile.lastLoginAt ?? payload.timestamp).toLocal();

    return LoginSessionSnapshot(
      authenticated: true,
      displayName: profile.displayName,
      avatarUrl: profile.avatarUrl,
      provider: displayProvider ?? profile.registrationProvider,
      environment: payload.sandbox ? 'SANDBOX' : 'PRODUCTION',
      publicUserId: profile.publicUserId,
      boundProviders: profile.boundProviders,
      accountStatus: profile.accountStatus,
      providerBound: payload.providerBound || profile.boundProviders.isNotEmpty,
      clientType: 'APP',
      deviceId: 'memento-med-mobile-dev',
      deviceName: 'Memento Med mobile client',
      tokenType: payload.tokenType,
      accessTokenStatus: payload.accessToken.isEmpty ? 'NONE' : 'ACTIVE',
      refreshTokenStatus: payload.refreshToken.isEmpty ? 'NONE' : 'ACTIVE',
      accessToken: payload.accessToken,
      refreshToken: payload.refreshToken,
      lastLoginAt: loginAt,
      accessTokenExpiresAt: payload.timestamp.toLocal().add(
        Duration(seconds: payload.expiresIn),
      ),
      refreshTokenExpiresAt: payload.timestamp.toLocal().add(
        Duration(seconds: payload.refreshExpiresIn),
      ),
      trustedDeviceEnabled: profile.trustedDeviceEnabled,
      phoneBound: profile.phoneBound,
      backendEndpoint: backendEndpoint,
    );
  }

  /// Loads the persisted profile and falls back to login claims during rolling backend restarts.
  ///
  /// @param payload login payload returned by the identity service
  /// @return persisted profile when available, otherwise a token-based fallback profile
  Future<IdentityAccountProfilePayload> _loadProfileOrFallback(
    IdentityLoginPayload payload,
  ) async {
    try {
      return await _identityAuthApiClient.getCurrentAccountProfile(
        accessToken: payload.accessToken,
      );
    } catch (_) {
      return _fallbackProfile(payload);
    }
  }

  IdentityAccountProfilePayload _fallbackProfile(IdentityLoginPayload payload) {
    final phoneLogin = payload.provider == 'PHONE';
    return IdentityAccountProfilePayload(
      publicUserId: payload.publicUserId,
      displayName: payload.provider == 'DEV'
          ? 'Memento Med Dev Learner'
          : 'Memento Med Learner',
      avatarUrl: '',
      accountStatus: 'ENABLED',
      registrationProvider: payload.provider,
      lastLoginAt: payload.timestamp,
      phoneBound: phoneLogin,
      trustedDeviceEnabled: false,
      boundProviders: payload.providerBound && !phoneLogin
          ? [payload.provider]
          : const [],
    );
  }

  /// Refreshes the locally cached account profile only when the caller asks for it.
  ///
  /// @param currentSession current cached login session
  /// @return refreshed login session, or the current session when refresh fails
  Future<LoginSessionSnapshot> refreshCurrentProfile(
    LoginSessionSnapshot currentSession,
  ) async {
    if (!currentSession.authenticated || currentSession.accessToken.isEmpty) {
      return currentSession;
    }
    try {
      final profile = await _identityAuthApiClient.getCurrentAccountProfile(
        accessToken: currentSession.accessToken,
      );
      final refreshedSession = currentSession.copyWith(
        displayName: profile.displayName,
        avatarUrl: profile.avatarUrl,
        publicUserId: profile.publicUserId,
        boundProviders: profile.boundProviders,
        accountStatus: profile.accountStatus,
        providerBound:
            currentSession.providerBound || profile.boundProviders.isNotEmpty,
        trustedDeviceEnabled: profile.trustedDeviceEnabled,
        phoneBound: profile.phoneBound,
        lastLoginAt: profile.lastLoginAt?.toLocal(),
      );
      await _writeCachedSession(refreshedSession);
      return refreshedSession;
    } catch (_) {
      return currentSession;
    }
  }

  /// Logs out from the identity service and clears local authentication state.
  ///
  /// <p>The mobile client clears local credentials even if the backend logout request fails, because
  /// the learner explicitly asked this device to sign out.</p>
  ///
  /// @param currentSession current cached login session
  /// @return unauthenticated login session snapshot
  Future<LoginSessionSnapshot> logout(
    LoginSessionSnapshot currentSession,
  ) async {
    if (currentSession.authenticated &&
        currentSession.refreshToken.isNotEmpty) {
      try {
        await _identityAuthApiClient.logout(
          refreshToken: currentSession.refreshToken,
          accessToken: currentSession.accessToken,
        );
      } catch (_) {
        // Local logout must still complete when the network or backend is unavailable.
      }
    }
    await _clearCachedSession();
    return LoginSessionSnapshot.unauthenticated();
  }

  bool _canRestore(LoginSessionSnapshot session) {
    return session.authenticated &&
        session.publicUserId.isNotEmpty &&
        session.refreshToken.isNotEmpty &&
        session.refreshTokenExpiresAt.isAfter(DateTime.now());
  }

  Future<LoginSessionSnapshot?> _readCachedSession() async {
    try {
      return await _loginSessionStorage.read();
    } catch (_) {
      return null;
    }
  }

  Future<void> _writeCachedSession(LoginSessionSnapshot session) async {
    try {
      await _loginSessionStorage.write(session);
    } catch (_) {
      // Secure storage can be unavailable in widget tests or unsupported previews.
    }
  }

  Future<void> _clearCachedSession() async {
    try {
      await _loginSessionStorage.clear();
    } catch (_) {
      // Secure storage can be unavailable in widget tests or unsupported previews.
    }
  }
}
