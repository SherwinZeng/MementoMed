import '../domain/entities/login_session_snapshot.dart';
import '../infrastructure/identity_auth_api_client.dart';

/// Provides login session information for authentication account screens.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class LoginSessionService {
  LoginSessionService({IdentityAuthApiClient? identityAuthApiClient})
    : _identityAuthApiClient = identityAuthApiClient ?? IdentityAuthApiClient();

  final IdentityAuthApiClient _identityAuthApiClient;

  /// Loads the current local login session snapshot.
  ///
  /// @return login session snapshot prepared for presentation
  LoginSessionSnapshot loadCurrentSession() {
    return LoginSessionSnapshot.unauthenticated();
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
    final loginAt = payload.timestamp.toLocal();

    return LoginSessionSnapshot(
      authenticated: true,
      displayName: 'Memento Med Learner',
      provider: payload.provider,
      environment: payload.sandbox ? 'SANDBOX' : 'PRODUCTION',
      publicUserId: payload.publicUserId,
      providerBound: payload.providerBound,
      clientType: 'APP',
      deviceId: 'memento-med-mobile-dev',
      deviceName: 'Memento Med mobile client',
      tokenType: payload.tokenType,
      accessTokenStatus: payload.accessToken.isEmpty ? 'NONE' : 'ACTIVE',
      refreshTokenStatus: payload.refreshToken.isEmpty ? 'NONE' : 'ACTIVE',
      accessToken: payload.accessToken,
      refreshToken: payload.refreshToken,
      lastLoginAt: loginAt,
      accessTokenExpiresAt: loginAt.add(Duration(seconds: payload.expiresIn)),
      refreshTokenExpiresAt: loginAt.add(
        Duration(seconds: payload.refreshExpiresIn),
      ),
      trustedDeviceEnabled: false,
      phoneBound: false,
      backendEndpoint: 'POST /api/v1/identity/auth/alipay/sandbox-login',
    );
  }

  /// Clears local authentication state until server-side logout is introduced.
  ///
  /// @return unauthenticated login session snapshot
  LoginSessionSnapshot logout() {
    return LoginSessionSnapshot.unauthenticated();
  }
}
