/// Snapshot of the current Memento Med login session shown in the mobile client.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class LoginSessionSnapshot {
  const LoginSessionSnapshot({
    required this.authenticated,
    required this.displayName,
    required this.provider,
    required this.environment,
    required this.publicUserId,
    required this.providerBound,
    required this.clientType,
    required this.deviceId,
    required this.deviceName,
    required this.tokenType,
    required this.accessTokenStatus,
    required this.refreshTokenStatus,
    required this.lastLoginAt,
    required this.accessTokenExpiresAt,
    required this.refreshTokenExpiresAt,
    required this.trustedDeviceEnabled,
    required this.phoneBound,
    required this.backendEndpoint,
  });

  final bool authenticated;
  final String displayName;
  final String provider;
  final String environment;
  final String publicUserId;
  final bool providerBound;
  final String clientType;
  final String deviceId;
  final String deviceName;
  final String tokenType;
  final String accessTokenStatus;
  final String refreshTokenStatus;
  final DateTime lastLoginAt;
  final DateTime accessTokenExpiresAt;
  final DateTime refreshTokenExpiresAt;
  final bool trustedDeviceEnabled;
  final bool phoneBound;
  final String backendEndpoint;
}
