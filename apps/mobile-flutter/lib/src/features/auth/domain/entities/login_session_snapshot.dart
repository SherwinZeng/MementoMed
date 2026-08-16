/// Snapshot of the current Memento Med login session shown in the mobile client.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class LoginSessionSnapshot {
  const LoginSessionSnapshot({
    required this.authenticated,
    required this.displayName,
    required this.avatarUrl,
    required this.provider,
    required this.environment,
    required this.publicUserId,
    required this.boundProviders,
    required this.accountStatus,
    required this.providerBound,
    required this.clientType,
    required this.deviceId,
    required this.deviceName,
    required this.tokenType,
    required this.accessTokenStatus,
    required this.refreshTokenStatus,
    required this.accessToken,
    required this.refreshToken,
    required this.lastLoginAt,
    required this.accessTokenExpiresAt,
    required this.refreshTokenExpiresAt,
    required this.trustedDeviceEnabled,
    required this.phoneBound,
    required this.backendEndpoint,
    this.clinicalTrainingStage = '',
    this.primaryDepartment = '',
  });

  final bool authenticated;
  final String displayName;
  final String avatarUrl;
  final String provider;
  final String environment;
  final String publicUserId;
  final List<String> boundProviders;
  final String accountStatus;
  final bool providerBound;
  final String clientType;
  final String deviceId;
  final String deviceName;
  final String tokenType;
  final String accessTokenStatus;
  final String refreshTokenStatus;
  final String accessToken;
  final String refreshToken;
  final DateTime lastLoginAt;
  final DateTime accessTokenExpiresAt;
  final DateTime refreshTokenExpiresAt;
  final bool trustedDeviceEnabled;
  final bool phoneBound;
  final String backendEndpoint;
  final String clinicalTrainingStage;
  final String primaryDepartment;

  /// Builds a copy with selected account or token fields replaced.
  ///
  /// @return copied login session snapshot
  LoginSessionSnapshot copyWith({
    bool? authenticated,
    String? displayName,
    String? avatarUrl,
    String? provider,
    String? environment,
    String? publicUserId,
    List<String>? boundProviders,
    String? accountStatus,
    bool? providerBound,
    String? clientType,
    String? deviceId,
    String? deviceName,
    String? tokenType,
    String? accessTokenStatus,
    String? refreshTokenStatus,
    String? accessToken,
    String? refreshToken,
    DateTime? lastLoginAt,
    DateTime? accessTokenExpiresAt,
    DateTime? refreshTokenExpiresAt,
    bool? trustedDeviceEnabled,
    bool? phoneBound,
    String? backendEndpoint,
    String? clinicalTrainingStage,
    String? primaryDepartment,
  }) {
    return LoginSessionSnapshot(
      authenticated: authenticated ?? this.authenticated,
      displayName: displayName ?? this.displayName,
      avatarUrl: avatarUrl ?? this.avatarUrl,
      provider: provider ?? this.provider,
      environment: environment ?? this.environment,
      publicUserId: publicUserId ?? this.publicUserId,
      boundProviders: boundProviders ?? this.boundProviders,
      accountStatus: accountStatus ?? this.accountStatus,
      providerBound: providerBound ?? this.providerBound,
      clientType: clientType ?? this.clientType,
      deviceId: deviceId ?? this.deviceId,
      deviceName: deviceName ?? this.deviceName,
      tokenType: tokenType ?? this.tokenType,
      accessTokenStatus: accessTokenStatus ?? this.accessTokenStatus,
      refreshTokenStatus: refreshTokenStatus ?? this.refreshTokenStatus,
      accessToken: accessToken ?? this.accessToken,
      refreshToken: refreshToken ?? this.refreshToken,
      lastLoginAt: lastLoginAt ?? this.lastLoginAt,
      accessTokenExpiresAt: accessTokenExpiresAt ?? this.accessTokenExpiresAt,
      refreshTokenExpiresAt:
          refreshTokenExpiresAt ?? this.refreshTokenExpiresAt,
      trustedDeviceEnabled: trustedDeviceEnabled ?? this.trustedDeviceEnabled,
      phoneBound: phoneBound ?? this.phoneBound,
      backendEndpoint: backendEndpoint ?? this.backendEndpoint,
      clinicalTrainingStage:
          clinicalTrainingStage ?? this.clinicalTrainingStage,
      primaryDepartment: primaryDepartment ?? this.primaryDepartment,
    );
  }

  /// Builds a signed-out login session snapshot for first launch and logout.
  ///
  /// @return unauthenticated login session snapshot
  factory LoginSessionSnapshot.unauthenticated() {
    final now = DateTime.now();

    return LoginSessionSnapshot(
      authenticated: false,
      displayName: '',
      avatarUrl: '',
      provider: '',
      environment: '',
      publicUserId: '',
      boundProviders: const [],
      accountStatus: '',
      providerBound: false,
      clientType: 'APP',
      deviceId: '',
      deviceName: '',
      tokenType: '',
      accessTokenStatus: 'NONE',
      refreshTokenStatus: 'NONE',
      accessToken: '',
      refreshToken: '',
      lastLoginAt: now,
      accessTokenExpiresAt: now,
      refreshTokenExpiresAt: now,
      trustedDeviceEnabled: false,
      phoneBound: false,
      backendEndpoint: 'POST /api/v1/identity/auth/alipay/sandbox-login',
    );
  }
}
