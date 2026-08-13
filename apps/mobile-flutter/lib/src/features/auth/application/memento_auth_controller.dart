import 'package:flutter/foundation.dart';

import '../domain/entities/login_session_snapshot.dart';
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
      super(loginSessionService.loadCurrentSession());

  final LoginSessionService _loginSessionService;

  /// Exchanges an Alipay sandbox code and updates the current login session.
  ///
  /// @param authorizationCode authorization code returned by Alipay SDK
  Future<void> loginWithAlipaySandboxCode(String authorizationCode) async {
    value = await _loginSessionService.loginWithAlipaySandboxCode(
      authorizationCode,
    );
  }

  /// Clears the current local login session.
  void logout() {
    value = _loginSessionService.logout();
  }
}
