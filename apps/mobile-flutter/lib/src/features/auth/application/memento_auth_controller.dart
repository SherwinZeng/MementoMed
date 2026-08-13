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
  MementoAuthController({LoginSessionService? loginSessionService})
    : this._(loginSessionService ?? LoginSessionService());

  MementoAuthController._(LoginSessionService loginSessionService)
    : _loginSessionService = loginSessionService,
      super(LoginSessionSnapshot.unauthenticated()) {
    unawaited(restoreLocalSession());
  }

  final LoginSessionService _loginSessionService;

  /// Restores the cached login session from mobile secure storage.
  Future<void> restoreLocalSession() async {
    final restoredSession = await _loginSessionService.loadCurrentSession();
    if (!value.authenticated) {
      value = restoredSession;
    }
  }

  /// Exchanges an Alipay sandbox code and updates the current login session.
  ///
  /// @param authorizationCode authorization code returned by Alipay SDK
  Future<void> loginWithAlipaySandboxCode(String authorizationCode) async {
    value = await _loginSessionService.loginWithAlipaySandboxCode(
      authorizationCode,
    );
  }

  /// Issues a development login session and updates the current state.
  Future<void> loginWithDevelopmentAccount({
    required String displayProvider,
  }) async {
    value = await _loginSessionService.loginWithDevelopmentAccount(
      displayProvider: displayProvider,
    );
  }

  /// Requests a phone SMS verification code after slide verification.
  ///
  /// @param phoneNumber phone number entered by the learner
  /// @return SMS verification code send payload
  Future<PhoneSmsCodePayload> sendPhoneSmsCode(String phoneNumber) {
    return _loginSessionService.sendPhoneSmsCode(phoneNumber);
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
    value = await _loginSessionService.loginWithPhoneSmsCode(
      phoneNumber: phoneNumber,
      verificationCode: verificationCode,
      displayProvider: displayProvider,
    );
  }

  /// Refreshes cached account profile data only when the user or app asks for it.
  Future<void> refreshCurrentProfile() async {
    value = await _loginSessionService.refreshCurrentProfile(value);
  }

  /// Revokes the current backend session and clears local login state.
  Future<void> logout() async {
    value = await _loginSessionService.logout(value);
  }
}
