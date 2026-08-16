import 'dart:async';
import 'dart:typed_data';

import '../domain/entities/login_session_snapshot.dart';
import '../domain/login_session_storage.dart';
import '../infrastructure/identity_auth_api_client.dart';
import '../infrastructure/device_identity_service.dart';
import '../infrastructure/apple_authorization_service.dart';
import '../infrastructure/secure_login_session_storage.dart';

/// Provides login session information for authentication account screens.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class LoginSessionService {
  LoginSessionService({
    IdentityAuthApiClient? identityAuthApiClient,
    LoginSessionStorage? loginSessionStorage,
    DeviceIdentityService? deviceIdentityService,
    AppleAuthorizationService? appleAuthorizationService,
  }) : _identityAuthApiClient =
           identityAuthApiClient ?? IdentityAuthApiClient(),
       _loginSessionStorage =
           loginSessionStorage ?? SecureLoginSessionStorage(),
       _deviceIdentityService =
           deviceIdentityService ?? DeviceIdentityService(),
       _appleAuthorizationService =
           appleAuthorizationService ?? NativeAppleAuthorizationService();

  final IdentityAuthApiClient _identityAuthApiClient;
  final LoginSessionStorage _loginSessionStorage;
  final DeviceIdentityService _deviceIdentityService;
  final AppleAuthorizationService _appleAuthorizationService;

  /// Authorizes a social provider for the current account.
  Future<AccountSocialAuthorizationPayload> authorizeAccountSocialBinding({
    required String accessToken,
    required String provider,
  }) async {
    if (provider == 'APPLE') {
      final proof = await _appleAuthorizationService.authorize();
      return _identityAuthApiClient.authorizeAccountSocialBinding(
        accessToken: accessToken,
        provider: provider,
        authorizationCode: proof.authorizationCode,
        developmentSimulation: false,
        identityToken: proof.identityToken,
        rawNonce: proof.rawNonce,
        givenName: proof.givenName,
        familyName: proof.familyName,
      );
    }
    return _identityAuthApiClient.authorizeAccountSocialBinding(
      accessToken: accessToken,
      provider: provider,
      authorizationCode:
          '${provider.toLowerCase()}-${DateTime.now().microsecondsSinceEpoch}',
    );
  }

  /// Sends SMS verification to the current account phone.
  Future<PhoneSmsCodePayload> sendAccountSocialBindingSmsCode({
    required String accessToken,
    required String bindingTicket,
  }) {
    return _identityAuthApiClient.sendAccountSocialBindingSmsCode(
      accessToken: accessToken,
      bindingTicket: bindingTicket,
      slideVerified: true,
    );
  }

  /// Confirms a social provider binding or replacement.
  Future<AccountSocialBindingPayload> confirmAccountSocialBinding({
    required String accessToken,
    required String bindingTicket,
    required String verificationCode,
  }) {
    return _identityAuthApiClient.confirmAccountSocialBinding(
      accessToken: accessToken,
      bindingTicket: bindingTicket,
      verificationCode: verificationCode,
    );
  }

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
    final device = await _deviceIdentityService.load();
    final payload = await _identityAuthApiClient.loginWithAlipaySandboxCode(
      authorizationCode: authorizationCode,
      deviceId: device.installationId,
      deviceName: device.deviceName,
    );
    if (payload.phoneBindingRequired) {
      throw IdentityPhoneBindingRequiredException(
        bindingTicket: payload.bindingTicket,
        expiresIn: payload.bindingExpiresIn,
        message: payload.statusMessage,
      );
    }
    final session = await _toSessionSnapshot(
      payload,
      backendEndpoint: 'POST /api/v1/identity/auth/alipay/sandbox-login',
    );
    await _writeCachedSession(session);
    return session;
  }

  /// Performs native Apple authorization and stores the resulting local session.
  Future<LoginSessionSnapshot> loginWithApple({
    required String displayProvider,
  }) async {
    final proof = await _appleAuthorizationService.authorize();
    final device = await _deviceIdentityService.load();
    final payload = await _identityAuthApiClient.loginWithApple(
      authorizationCode: proof.authorizationCode,
      identityToken: proof.identityToken,
      rawNonce: proof.rawNonce,
      givenName: proof.givenName,
      familyName: proof.familyName,
      deviceId: device.installationId,
      deviceName: device.deviceName,
    );
    if (payload.phoneBindingRequired) {
      throw IdentityPhoneBindingRequiredException(
        bindingTicket: payload.bindingTicket,
        expiresIn: payload.bindingExpiresIn,
        message: payload.statusMessage,
      );
    }
    final session = await _toSessionSnapshot(
      payload,
      backendEndpoint: 'POST /api/v1/identity/auth/apple/login',
      displayProvider: displayProvider,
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
    final device = await _deviceIdentityService.load();
    final payload = await _identityAuthApiClient.loginWithDevelopmentAccount(
      deviceId: device.installationId,
      deviceName: device.deviceName,
    );
    final session = await _toSessionSnapshot(
      payload,
      backendEndpoint: 'POST /api/v1/identity/auth/dev-login',
      displayProvider: displayProvider,
    );
    await _writeCachedSession(session);
    return session;
  }

  /// Simulates one external provider without bypassing mandatory phone binding.
  ///
  /// @param provider external provider code
  /// @param displayProvider localized provider label
  /// @return authenticated login session snapshot
  Future<LoginSessionSnapshot> loginWithDevelopmentSocialAccount({
    required String provider,
    required String displayProvider,
  }) async {
    final device = await _deviceIdentityService.load();
    final payload = await _identityAuthApiClient
        .loginWithDevelopmentSocialAccount(
          provider: provider,
          deviceId: device.installationId,
          deviceName: device.deviceName,
        );
    if (payload.phoneBindingRequired) {
      throw IdentityPhoneBindingRequiredException(
        bindingTicket: payload.bindingTicket,
        expiresIn: payload.bindingExpiresIn,
        message: payload.statusMessage,
      );
    }
    final session = await _toSessionSnapshot(
      payload,
      backendEndpoint: 'POST /api/v1/identity/auth/dev-social-login',
      displayProvider: displayProvider,
    );
    await _writeCachedSession(session);
    return session;
  }

  /// Requests a phone SMS verification code after mobile slide verification.
  ///
  /// @param phoneNumber phone number entered by the learner
  /// @return SMS verification code send payload
  Future<PhoneSmsCodePayload> sendPhoneSmsCode(
    String phoneNumber, {
    String? socialBindingTicket,
  }) {
    return _identityAuthApiClient.sendPhoneSmsCode(
      phoneNumber: phoneNumber,
      slideVerified: true,
      purpose: socialBindingTicket == null ? 'LOGIN' : 'BIND_PHONE',
      bindingTicket: socialBindingTicket,
    );
  }

  /// Completes mandatory phone binding and creates or resolves the canonical account.
  ///
  /// @param bindingTicket one-time social binding ticket
  /// @param phoneNumber phone number verified by the learner
  /// @param verificationCode code sent with binding template 100004
  /// @param displayProvider localized provider label shown in the app
  /// @return authenticated login session snapshot
  Future<LoginSessionSnapshot> completeSocialPhoneBinding({
    required String bindingTicket,
    required String phoneNumber,
    required String verificationCode,
    required String displayProvider,
  }) async {
    final payload = await _identityAuthApiClient.completeSocialPhoneBinding(
      bindingTicket: bindingTicket,
      phoneNumber: phoneNumber,
      verificationCode: verificationCode,
    );
    final session = await _toSessionSnapshot(
      payload,
      backendEndpoint: 'POST /api/v1/identity/auth/phone/social-binding',
      displayProvider: displayProvider,
    );
    await _writeCachedSession(session);
    return session;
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
    final device = await _deviceIdentityService.load();
    final payload = await _identityAuthApiClient.loginWithPhoneSmsCode(
      phoneNumber: phoneNumber,
      verificationCode: verificationCode,
      deviceId: device.installationId,
      deviceName: device.deviceName,
    );
    final session = await _toSessionSnapshot(
      payload,
      backendEndpoint: 'POST /api/v1/identity/auth/phone/login',
      displayProvider: displayProvider,
    );
    await _writeCachedSession(session);
    return session;
  }

  /// Rotates an authenticated session and durably stores both replacement tokens.
  ///
  /// <p>Unlike ordinary profile caching, token rotation uses a strict secure-storage write. The
  /// previous refresh token is already consumed by the server and must never remain cached.</p>
  ///
  /// @param currentSession authenticated session whose refresh token will be consumed
  /// @return session containing the replacement token pair
  Future<LoginSessionSnapshot> refreshApplicationTokens(
    LoginSessionSnapshot currentSession,
  ) async {
    if (!currentSession.authenticated || currentSession.refreshToken.isEmpty) {
      throw const IdentityAuthApiException(
        'Sign in again to continue.',
        code: 'REFRESH_TOKEN_REQUIRED',
        statusCode: 401,
      );
    }
    final payload = await _identityAuthApiClient.refreshApplicationTokens(
      refreshToken: currentSession.refreshToken,
      deviceId: currentSession.deviceId,
    );
    final timestamp = payload.timestamp.toLocal();
    final refreshedSession = currentSession.copyWith(
      tokenType: payload.tokenType,
      accessToken: payload.accessToken,
      refreshToken: payload.refreshToken,
      deviceId: payload.deviceId,
      accessTokenStatus: 'ACTIVE',
      refreshTokenStatus: 'ACTIVE',
      accessTokenExpiresAt: timestamp.add(Duration(seconds: payload.expiresIn)),
      refreshTokenExpiresAt: timestamp.add(
        Duration(seconds: payload.refreshExpiresIn),
      ),
    );
    try {
      await _loginSessionStorage.write(refreshedSession);
    } catch (_) {
      await _clearCachedSession();
      throw const IdentityAuthApiException(
        'The renewed session could not be stored securely. Sign in again.',
        code: 'REFRESH_TOKEN_STORAGE_FAILED',
      );
    }
    return refreshedSession;
  }

  Future<LoginSessionSnapshot> _toSessionSnapshot(
    IdentityLoginPayload payload, {
    required String backendEndpoint,
    String? displayProvider,
  }) async {
    final profile = await _loadProfileOrFallback(payload);
    final device = await _deviceIdentityService.load();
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
      deviceId: payload.deviceId,
      deviceName: device.deviceName,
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
      clinicalTrainingStage: profile.clinicalTrainingStage,
      primaryDepartment: profile.primaryDepartment,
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
        clinicalTrainingStage: profile.clinicalTrainingStage,
        primaryDepartment: profile.primaryDepartment,
      );
      await _writeCachedSession(refreshedSession);
      return refreshedSession;
    } catch (_) {
      return currentSession;
    }
  }

  /// Updates account personal information and persists the refreshed local snapshot.
  ///
  /// @param currentSession current authenticated login session
  /// @param accessToken usable Memento Med access token
  /// @param displayName user-facing account nickname
  /// @param clinicalTrainingStage selected clinical training stage code
  /// @param primaryDepartment selected primary medical department code
  /// @return login session containing the refreshed account profile
  Future<LoginSessionSnapshot> updateCurrentProfile({
    required LoginSessionSnapshot currentSession,
    required String accessToken,
    required String displayName,
    required String clinicalTrainingStage,
    required String primaryDepartment,
  }) async {
    final profile = await _identityAuthApiClient.updateCurrentAccountProfile(
      accessToken: accessToken,
      displayName: displayName,
      clinicalTrainingStage: clinicalTrainingStage,
      primaryDepartment: primaryDepartment,
    );
    final updatedSession = currentSession.copyWith(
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
      clinicalTrainingStage: profile.clinicalTrainingStage,
      primaryDepartment: profile.primaryDepartment,
    );
    await _writeCachedSession(updatedSession);
    return updatedSession;
  }

  /// Loads active account devices through the trusted current session.
  Future<List<IdentityDevicePayload>> loadAccountDevices({
    required String accessToken,
  }) {
    return _identityAuthApiClient.getAccountDevices(accessToken: accessToken);
  }

  /// Sends current-phone verification before trusting this installation.
  Future<DeviceTrustSmsCodePayload> sendCurrentDeviceTrustSmsCode({
    required String accessToken,
  }) {
    return _identityAuthApiClient.sendCurrentDeviceTrustSmsCode(
      accessToken: accessToken,
      slideVerified: true,
    );
  }

  /// Confirms the verification code and updates the cached trust flag.
  Future<LoginSessionSnapshot> trustCurrentDevice({
    required LoginSessionSnapshot currentSession,
    required String accessToken,
    required String verificationCode,
  }) async {
    await _identityAuthApiClient.trustCurrentDevice(
      accessToken: accessToken,
      verificationCode: verificationCode,
    );
    final updatedSession = currentSession.copyWith(trustedDeviceEnabled: true);
    await _writeCachedSession(updatedSession);
    return updatedSession;
  }

  /// Remotely signs another account device out.
  Future<IdentityDeviceRevocationPayload> revokeAccountDevice({
    required String accessToken,
    required String deviceId,
  }) {
    return _identityAuthApiClient.revokeAccountDevice(
      accessToken: accessToken,
      deviceId: deviceId,
    );
  }

  /// Uploads an avatar and persists the new URL in the local login session.
  ///
  /// @param currentSession authenticated local session
  /// @param fileBytes selected avatar image bytes
  /// @param fileName local file name used for multipart metadata
  /// @return login session containing the new avatar URL
  Future<LoginSessionSnapshot> uploadCurrentAvatar({
    required LoginSessionSnapshot currentSession,
    required Uint8List fileBytes,
    required String fileName,
  }) async {
    if (!currentSession.authenticated || currentSession.accessToken.isEmpty) {
      throw const IdentityAuthApiException(
        'Sign in before updating the account avatar.',
      );
    }
    final payload = await _identityAuthApiClient.uploadCurrentAccountAvatar(
      accessToken: currentSession.accessToken,
      fileBytes: fileBytes,
      fileName: fileName,
    );
    final updatedSession = currentSession.copyWith(
      avatarUrl: payload.avatarUrl,
    );
    await _writeCachedSession(updatedSession);
    return updatedSession;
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

  /// Clears local credentials after the gateway rejects the current access token.
  ///
  /// <p>No backend logout call is attempted because the access token is already invalid.</p>
  ///
  /// @return unauthenticated login session snapshot
  Future<LoginSessionSnapshot> invalidateLocalSession() async {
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
