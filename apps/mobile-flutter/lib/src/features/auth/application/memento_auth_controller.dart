import 'dart:async';

import 'package:flutter/foundation.dart';

import '../domain/entities/login_session_snapshot.dart';
import '../infrastructure/identity_auth_api_client.dart';
import 'login_session_service.dart';

/// Coordinates mobile authentication state between presentation and services.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class MementoAuthController extends ValueNotifier<LoginSessionSnapshot> {
  static const Duration _accessTokenRenewalSkew = Duration(seconds: 30);

  MementoAuthController({LoginSessionService? loginSessionService})
    : this._(loginSessionService ?? LoginSessionService());

  MementoAuthController._(LoginSessionService loginSessionService)
    : _loginSessionService = loginSessionService,
      super(LoginSessionSnapshot.unauthenticated()) {
    unawaited(restoreLocalSession());
  }

  final LoginSessionService _loginSessionService;
  Future<LoginSessionSnapshot>? _refreshOperation;

  /// Restores the cached login session from mobile secure storage.
  Future<void> restoreLocalSession() async {
    final restoredSession = await _loginSessionService.loadCurrentSession();
    if (!value.authenticated) {
      value = restoredSession;
    }
    if (value.authenticated &&
        !value.accessTokenExpiresAt.isAfter(
          DateTime.now().add(_accessTokenRenewalSkew),
        )) {
      try {
        await getValidAccessToken();
      } catch (_) {
        // Session renewal already clears invalid local credentials.
      }
    }
  }

  /// Returns a usable access token and silently rotates the session when needed.
  ///
  /// <p>Concurrent protected requests share one in-flight refresh operation. A caller may force
  /// renewal after receiving an HTTP 401, but the protected request itself must retry only once.</p>
  ///
  /// @param forceRefresh whether the current access token must be replaced immediately
  /// @return valid access token for a gateway request
  Future<String> getValidAccessToken({bool forceRefresh = false}) async {
    final currentSession = value;
    if (!currentSession.authenticated || currentSession.refreshToken.isEmpty) {
      throw const IdentityAuthApiException(
        'Sign in again to continue.',
        code: 'AUTHENTICATION_REQUIRED',
        statusCode: 401,
      );
    }
    final now = DateTime.now();
    if (!forceRefresh &&
        currentSession.accessToken.isNotEmpty &&
        currentSession.accessTokenExpiresAt.isAfter(
          now.add(_accessTokenRenewalSkew),
        )) {
      return currentSession.accessToken;
    }
    if (!currentSession.refreshTokenExpiresAt.isAfter(now)) {
      await invalidateSession();
      throw const IdentityAuthApiException(
        'Your login session has expired. Sign in again.',
        code: 'REFRESH_TOKEN_EXPIRED',
        statusCode: 401,
      );
    }

    final activeOperation = _refreshOperation;
    if (activeOperation != null) {
      return (await activeOperation).accessToken;
    }
    final operation = _refreshAndPublish(currentSession);
    _refreshOperation = operation;
    try {
      return (await operation).accessToken;
    } finally {
      if (identical(_refreshOperation, operation)) {
        _refreshOperation = null;
      }
    }
  }

  Future<LoginSessionSnapshot> _refreshAndPublish(
    LoginSessionSnapshot currentSession,
  ) async {
    try {
      final refreshedSession = await _loginSessionService
          .refreshApplicationTokens(currentSession);
      value = refreshedSession;
      return refreshedSession;
    } catch (_) {
      value = await _loginSessionService.invalidateLocalSession();
      rethrow;
    }
  }

  /// Exchanges an Alipay sandbox code and updates the current login session.
  ///
  /// @param authorizationCode authorization code returned by Alipay SDK
  Future<void> loginWithAlipaySandboxCode(String authorizationCode) async {
    await _settleInFlightRefresh();
    value = await _loginSessionService.loginWithAlipaySandboxCode(
      authorizationCode,
    );
  }

  /// Performs native Sign in with Apple and updates the current account state.
  Future<void> loginWithApple({required String displayProvider}) async {
    await _settleInFlightRefresh();
    value = await _loginSessionService.loginWithApple(
      displayProvider: displayProvider,
    );
  }

  /// Issues a development login session and updates the current state.
  Future<void> loginWithDevelopmentAccount({
    required String displayProvider,
  }) async {
    await _settleInFlightRefresh();
    value = await _loginSessionService.loginWithDevelopmentAccount(
      displayProvider: displayProvider,
    );
  }

  /// Simulates an external provider and enforces first-login phone binding.
  Future<void> loginWithDevelopmentSocialAccount({
    required String provider,
    required String displayProvider,
  }) async {
    await _settleInFlightRefresh();
    value = await _loginSessionService.loginWithDevelopmentSocialAccount(
      provider: provider,
      displayProvider: displayProvider,
    );
  }

  /// Requests a phone SMS verification code after slide verification.
  ///
  /// @param phoneNumber phone number entered by the learner
  /// @return SMS verification code send payload
  Future<PhoneSmsCodePayload> sendPhoneSmsCode(
    String phoneNumber, {
    String? socialBindingTicket,
  }) {
    return _loginSessionService.sendPhoneSmsCode(
      phoneNumber,
      socialBindingTicket: socialBindingTicket,
    );
  }

  /// Completes mandatory phone binding after the first social OAuth login.
  Future<void> completeSocialPhoneBinding({
    required String bindingTicket,
    required String phoneNumber,
    required String verificationCode,
    required String displayProvider,
  }) async {
    await _settleInFlightRefresh();
    value = await _loginSessionService.completeSocialPhoneBinding(
      bindingTicket: bindingTicket,
      phoneNumber: phoneNumber,
      verificationCode: verificationCode,
      displayProvider: displayProvider,
    );
  }

  /// Exchanges a phone SMS code and updates the current login session.
  ///
  /// @param phoneNumber phone number entered by the learner
  /// @param verificationCode SMS verification code received by the learner
  /// @param displayProvider localized provider label shown in the app
  Future<void> loginWithPhoneSmsCode({
    required String phoneNumber,
    required String verificationCode,
    required String displayProvider,
  }) async {
    await _settleInFlightRefresh();
    value = await _loginSessionService.loginWithPhoneSmsCode(
      phoneNumber: phoneNumber,
      verificationCode: verificationCode,
      displayProvider: displayProvider,
    );
  }

  /// Refreshes cached account profile data only when the user or app asks for it.
  Future<void> refreshCurrentProfile() async {
    await getValidAccessToken();
    value = await _loginSessionService.refreshCurrentProfile(value);
  }

  /// Revises personal information and updates the observable cached profile.
  ///
  /// @param displayName user-facing account nickname
  /// @param clinicalTrainingStage selected clinical training stage code
  /// @param primaryDepartment selected primary medical department code
  Future<void> updateCurrentProfile({
    required String displayName,
    required String clinicalTrainingStage,
    required String primaryDepartment,
  }) async {
    final accessToken = await getValidAccessToken();
    try {
      value = await _loginSessionService.updateCurrentProfile(
        currentSession: value,
        accessToken: accessToken,
        displayName: displayName,
        clinicalTrainingStage: clinicalTrainingStage,
        primaryDepartment: primaryDepartment,
      );
    } on IdentityAuthApiException catch (error) {
      if (!_isRenewableAccessTokenError(error)) rethrow;
      final renewedToken = await getValidAccessToken(forceRefresh: true);
      value = await _loginSessionService.updateCurrentProfile(
        currentSession: value,
        accessToken: renewedToken,
        displayName: displayName,
        clinicalTrainingStage: clinicalTrainingStage,
        primaryDepartment: primaryDepartment,
      );
    }
  }

  /// Loads active login devices after verifying the current device is trusted.
  Future<List<IdentityDevicePayload>> loadAccountDevices() async {
    final accessToken = await getValidAccessToken();
    try {
      return await _loginSessionService.loadAccountDevices(
        accessToken: accessToken,
      );
    } on IdentityAuthApiException catch (error) {
      if (!_isRenewableAccessTokenError(error)) rethrow;
      final renewedToken = await getValidAccessToken(forceRefresh: true);
      return _loginSessionService.loadAccountDevices(accessToken: renewedToken);
    }
  }

  /// Sends current-phone verification before this installation becomes trusted.
  Future<DeviceTrustSmsCodePayload> sendCurrentDeviceTrustSmsCode() async {
    final accessToken = await getValidAccessToken();
    try {
      return await _loginSessionService.sendCurrentDeviceTrustSmsCode(
        accessToken: accessToken,
      );
    } on IdentityAuthApiException catch (error) {
      if (!_isRenewableAccessTokenError(error)) rethrow;
      final renewedToken = await getValidAccessToken(forceRefresh: true);
      return _loginSessionService.sendCurrentDeviceTrustSmsCode(
        accessToken: renewedToken,
      );
    }
  }

  /// Verifies the bound phone and marks the current installation trusted.
  Future<void> trustCurrentDevice(String verificationCode) async {
    final accessToken = await getValidAccessToken();
    try {
      value = await _loginSessionService.trustCurrentDevice(
        currentSession: value,
        accessToken: accessToken,
        verificationCode: verificationCode,
      );
    } on IdentityAuthApiException catch (error) {
      if (!_isRenewableAccessTokenError(error)) rethrow;
      final renewedToken = await getValidAccessToken(forceRefresh: true);
      value = await _loginSessionService.trustCurrentDevice(
        currentSession: value,
        accessToken: renewedToken,
        verificationCode: verificationCode,
      );
    }
  }

  /// Lets the trusted current device remotely sign another device out.
  Future<IdentityDeviceRevocationPayload> revokeAccountDevice(
    String deviceId,
  ) async {
    final accessToken = await getValidAccessToken();
    try {
      return await _loginSessionService.revokeAccountDevice(
        accessToken: accessToken,
        deviceId: deviceId,
      );
    } on IdentityAuthApiException catch (error) {
      if (!_isRenewableAccessTokenError(error)) rethrow;
      final renewedToken = await getValidAccessToken(forceRefresh: true);
      return _loginSessionService.revokeAccountDevice(
        accessToken: renewedToken,
        deviceId: deviceId,
      );
    }
  }

  /// Authorizes a provider before the current phone is verified.
  Future<AccountSocialAuthorizationPayload> authorizeAccountSocialBinding({
    required String provider,
  }) async {
    final accessToken = await getValidAccessToken();
    try {
      return await _loginSessionService.authorizeAccountSocialBinding(
        accessToken: accessToken,
        provider: provider,
      );
    } on IdentityAuthApiException catch (error) {
      if (!_isRenewableAccessTokenError(error)) rethrow;
      final renewedToken = await getValidAccessToken(forceRefresh: true);
      return _loginSessionService.authorizeAccountSocialBinding(
        accessToken: renewedToken,
        provider: provider,
      );
    }
  }

  /// Sends current-phone verification for a pending social binding.
  Future<PhoneSmsCodePayload> sendAccountSocialBindingSmsCode({
    required String bindingTicket,
  }) async {
    final accessToken = await getValidAccessToken();
    try {
      return await _loginSessionService.sendAccountSocialBindingSmsCode(
        accessToken: accessToken,
        bindingTicket: bindingTicket,
      );
    } on IdentityAuthApiException catch (error) {
      if (!_isRenewableAccessTokenError(error)) rethrow;
      final renewedToken = await getValidAccessToken(forceRefresh: true);
      return _loginSessionService.sendAccountSocialBindingSmsCode(
        accessToken: renewedToken,
        bindingTicket: bindingTicket,
      );
    }
  }

  /// Confirms a social binding and refreshes the locally cached profile.
  Future<AccountSocialBindingPayload> confirmAccountSocialBinding({
    required String bindingTicket,
    required String verificationCode,
  }) async {
    final accessToken = await getValidAccessToken();
    late AccountSocialBindingPayload result;
    try {
      result = await _loginSessionService.confirmAccountSocialBinding(
        accessToken: accessToken,
        bindingTicket: bindingTicket,
        verificationCode: verificationCode,
      );
    } on IdentityAuthApiException catch (error) {
      if (!_isRenewableAccessTokenError(error)) rethrow;
      final renewedToken = await getValidAccessToken(forceRefresh: true);
      result = await _loginSessionService.confirmAccountSocialBinding(
        accessToken: renewedToken,
        bindingTicket: bindingTicket,
        verificationCode: verificationCode,
      );
    }
    value = await _loginSessionService.refreshCurrentProfile(value);
    return result;
  }

  /// Uploads a selected avatar and updates the observable login session.
  Future<void> uploadCurrentAvatar({
    required Uint8List fileBytes,
    required String fileName,
  }) async {
    await getValidAccessToken();
    value = await _loginSessionService.uploadCurrentAvatar(
      currentSession: value,
      fileBytes: fileBytes,
      fileName: fileName,
    );
  }

  /// Revokes the current backend session and clears local login state.
  Future<void> logout() async {
    await _settleInFlightRefresh();
    value = await _loginSessionService.logout(value);
  }

  /// Clears an expired or gateway-rejected local authentication session.
  Future<void> invalidateSession() async {
    await _settleInFlightRefresh();
    value = await _loginSessionService.invalidateLocalSession();
  }

  Future<void> _settleInFlightRefresh() async {
    final activeOperation = _refreshOperation;
    if (activeOperation == null) {
      return;
    }
    try {
      await activeOperation;
    } catch (_) {
      // The explicit login or logout operation remains authoritative after refresh failure.
    }
  }

  bool _isRenewableAccessTokenError(IdentityAuthApiException error) {
    if (error.statusCode != 401) {
      return false;
    }
    return const {
      'TOKEN_MISSING',
      'TOKEN_INVALID',
      'TOKEN_ISSUER_INVALID',
      'TOKEN_EXPIRED',
      'TOKEN_CLAIM_MISSING',
      'SESSION_REVOKED',
    }.contains(error.code);
  }
}
