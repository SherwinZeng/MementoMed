import '../domain/entities/login_session_snapshot.dart';

/// Provides login session information for authentication account screens.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class LoginSessionService {
  const LoginSessionService();

  /// Loads the current local login session snapshot.
  ///
  /// @return login session snapshot prepared for presentation
  LoginSessionSnapshot loadCurrentSession() {
    final now = DateTime.now();

    return LoginSessionSnapshot(
      authenticated: true,
      displayName: '铭铭主任',
      provider: 'ALIPAY',
      environment: 'SANDBOX',
      publicUserId: 'usr_demo_mingming',
      providerBound: true,
      clientType: 'APP',
      deviceId: 'ios-simulator-iphone-17-pro-max',
      deviceName: 'iPhone 17 Pro Max',
      tokenType: 'Bearer',
      accessTokenStatus: 'ACTIVE',
      refreshTokenStatus: 'ACTIVE',
      lastLoginAt: now.subtract(const Duration(minutes: 12)),
      accessTokenExpiresAt: now.add(const Duration(hours: 2)),
      refreshTokenExpiresAt: now.add(const Duration(days: 30)),
      trustedDeviceEnabled: false,
      phoneBound: false,
      backendEndpoint: 'POST /api/v1/identity/auth/alipay/sandbox-login',
    );
  }
}
