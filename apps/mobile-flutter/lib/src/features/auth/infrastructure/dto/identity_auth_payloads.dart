part of '../identity_auth_api_client.dart';

// Identity transport payloads returned by gateway-routed authentication APIs.
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
/// Locale header supported by the identity service i18n resolver.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
enum IdentityLocaleHeader {
  simplifiedChinese('zh-CN');

  const IdentityLocaleHeader(this.value);

  final String value;
}

/// Current account profile payload returned by the identity service.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class IdentityAccountProfilePayload {
  const IdentityAccountProfilePayload({
    required this.publicUserId,
    required this.displayName,
    required this.avatarUrl,
    required this.accountStatus,
    required this.registrationProvider,
    required this.lastLoginAt,
    required this.phoneBound,
    required this.trustedDeviceEnabled,
    required this.boundProviders,
    this.clinicalTrainingStage = '',
    this.primaryDepartment = '',
  });

  final String publicUserId;
  final String displayName;
  final String avatarUrl;
  final String accountStatus;
  final String registrationProvider;
  final DateTime? lastLoginAt;
  final bool phoneBound;
  final bool trustedDeviceEnabled;
  final List<String> boundProviders;
  final String clinicalTrainingStage;
  final String primaryDepartment;

  /// Builds an account profile payload from the standard backend data object.
  factory IdentityAccountProfilePayload.fromJson(Map<String, Object?> json) {
    return IdentityAccountProfilePayload(
      publicUserId: _readRequiredString(json, 'publicUserId'),
      displayName: _readRequiredString(json, 'displayName'),
      avatarUrl: _readOptionalString(json, 'avatarUrl') ?? '',
      accountStatus: _readRequiredString(json, 'accountStatus'),
      registrationProvider: _readRequiredString(json, 'registrationProvider'),
      lastLoginAt: _readOptionalDateTime(json, 'lastLoginAt'),
      phoneBound: _readRequiredBool(json, 'phoneBound'),
      trustedDeviceEnabled: _readRequiredBool(json, 'trustedDeviceEnabled'),
      boundProviders: _readStringList(json, 'boundProviders'),
      clinicalTrainingStage:
          _readOptionalString(json, 'clinicalTrainingStage') ?? '',
      primaryDepartment: _readOptionalString(json, 'primaryDepartment') ?? '',
    );
  }
}

/// Provider authorization ticket for an authenticated bind or rebind operation.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class AccountSocialAuthorizationPayload {
  const AccountSocialAuthorizationPayload({
    required this.provider,
    required this.operation,
    required this.bindingTicket,
    required this.expiresIn,
    required this.maskedPhoneNumber,
  });

  final String provider;
  final String operation;
  final String bindingTicket;
  final int expiresIn;
  final String maskedPhoneNumber;

  /// Builds a provider authorization ticket from the identity response.
  factory AccountSocialAuthorizationPayload.fromJson(
    Map<String, Object?> json,
  ) {
    return AccountSocialAuthorizationPayload(
      provider: _readRequiredString(json, 'provider'),
      operation: _readRequiredString(json, 'operation'),
      bindingTicket: _readRequiredString(json, 'bindingTicket'),
      expiresIn: _readRequiredInt(json, 'expiresIn'),
      maskedPhoneNumber: _readRequiredString(json, 'maskedPhoneNumber'),
    );
  }
}

/// Completed social account binding payload.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class AccountSocialBindingPayload {
  const AccountSocialBindingPayload({
    required this.provider,
    required this.operation,
    required this.bound,
    required this.changed,
  });

  final String provider;
  final String operation;
  final bool bound;
  final bool changed;

  /// Builds a completed binding payload from the identity response.
  factory AccountSocialBindingPayload.fromJson(Map<String, Object?> json) {
    return AccountSocialBindingPayload(
      provider: _readRequiredString(json, 'provider'),
      operation: _readRequiredString(json, 'operation'),
      bound: _readRequiredBool(json, 'bound'),
      changed: _readRequiredBool(json, 'changed'),
    );
  }
}

/// Authenticated login payload returned by the identity service.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class IdentityLoginPayload {
  const IdentityLoginPayload({
    required this.provider,
    required this.sandbox,
    required this.publicUserId,
    required this.providerBound,
    required this.newUser,
    required this.status,
    required this.statusMessage,
    required this.applicationTokenIssued,
    required this.tokenType,
    required this.accessToken,
    required this.refreshToken,
    required this.expiresIn,
    required this.refreshExpiresIn,
    required this.deviceId,
    required this.timestamp,
    this.bindingTicket = '',
    this.bindingExpiresIn = 0,
  });

  final String provider;
  final bool sandbox;
  final String publicUserId;
  final bool providerBound;
  final bool newUser;
  final String status;
  final String statusMessage;
  final bool applicationTokenIssued;
  final String tokenType;
  final String accessToken;
  final String refreshToken;
  final int expiresIn;
  final int refreshExpiresIn;
  final String deviceId;
  final DateTime timestamp;
  final String bindingTicket;
  final int bindingExpiresIn;

  /// Whether the verified social identity must complete phone binding.
  bool get phoneBindingRequired =>
      status == 'PHONE_BINDING_REQUIRED' && bindingTicket.isNotEmpty;

  /// Builds a login payload from the standard backend API response data object.
  factory IdentityLoginPayload.fromJson(
    Map<String, Object?> json, {
    DateTime? timestamp,
  }) {
    return IdentityLoginPayload(
      provider: _readRequiredString(json, 'provider'),
      sandbox: _readRequiredBool(json, 'sandbox'),
      publicUserId: _readOptionalString(json, 'publicUserId') ?? '',
      providerBound: _readRequiredBool(json, 'providerBound'),
      newUser: _readRequiredBool(json, 'newUser'),
      status: _readRequiredString(json, 'status'),
      statusMessage: _readRequiredString(json, 'statusMessage'),
      applicationTokenIssued: _readRequiredBool(json, 'applicationTokenIssued'),
      tokenType: _readOptionalString(json, 'tokenType') ?? '',
      accessToken: _readOptionalString(json, 'accessToken') ?? '',
      refreshToken: _readOptionalString(json, 'refreshToken') ?? '',
      expiresIn: _readRequiredInt(json, 'expiresIn'),
      refreshExpiresIn: _readRequiredInt(json, 'refreshExpiresIn'),
      deviceId: _readOptionalString(json, 'deviceId') ?? '',
      timestamp: timestamp ?? DateTime.now(),
      bindingTicket: _readOptionalString(json, 'bindingTicket') ?? '',
      bindingExpiresIn: _readOptionalInt(json, 'bindingExpiresIn') ?? 0,
    );
  }
}

/// Rotated token pair returned by the identity refresh endpoint.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class IdentityTokenRefreshPayload {
  const IdentityTokenRefreshPayload({
    required this.tokenType,
    required this.accessToken,
    required this.refreshToken,
    required this.expiresIn,
    required this.refreshExpiresIn,
    required this.deviceId,
    required this.timestamp,
  });

  final String tokenType;
  final String accessToken;
  final String refreshToken;
  final int expiresIn;
  final int refreshExpiresIn;
  final String deviceId;
  final DateTime timestamp;

  /// Builds a rotated token payload from the standard backend data object.
  factory IdentityTokenRefreshPayload.fromJson(
    Map<String, Object?> json, {
    DateTime? timestamp,
  }) {
    return IdentityTokenRefreshPayload(
      tokenType: _readRequiredString(json, 'tokenType'),
      accessToken: _readRequiredString(json, 'accessToken'),
      refreshToken: _readRequiredString(json, 'refreshToken'),
      expiresIn: _readRequiredInt(json, 'expiresIn'),
      refreshExpiresIn: _readRequiredInt(json, 'refreshExpiresIn'),
      deviceId: _readRequiredString(json, 'deviceId'),
      timestamp: timestamp ?? DateTime.now(),
    );
  }
}

/// Privacy-safe login device returned by the identity service.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class IdentityDevicePayload {
  const IdentityDevicePayload({
    required this.deviceId,
    required this.deviceName,
    required this.clientType,
    required this.trusted,
    required this.current,
    required this.firstSeenAt,
    required this.lastActiveAt,
    required this.trustedAt,
  });

  final String deviceId;
  final String deviceName;
  final String clientType;
  final bool trusted;
  final bool current;
  final DateTime firstSeenAt;
  final DateTime lastActiveAt;
  final DateTime? trustedAt;

  /// Builds one account login device from the standard backend data object.
  factory IdentityDevicePayload.fromJson(Map<String, Object?> json) {
    return IdentityDevicePayload(
      deviceId: _readRequiredString(json, 'deviceId'),
      deviceName: _readRequiredString(json, 'deviceName'),
      clientType: _readRequiredString(json, 'clientType'),
      trusted: _readRequiredBool(json, 'trusted'),
      current: _readRequiredBool(json, 'current'),
      firstSeenAt: _readRequiredDateTime(json, 'firstSeenAt'),
      lastActiveAt: _readRequiredDateTime(json, 'lastActiveAt'),
      trustedAt: _readOptionalDateTime(json, 'trustedAt'),
    );
  }
}

/// SMS challenge returned before trusting the current device.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class DeviceTrustSmsCodePayload {
  const DeviceTrustSmsCodePayload({
    required this.sent,
    required this.expiresIn,
    required this.retryAfter,
    required this.maskedPhone,
    required this.debugCode,
  });

  final bool sent;
  final int expiresIn;
  final int retryAfter;
  final String maskedPhone;
  final String debugCode;

  /// Builds a trusted-device SMS challenge from the backend response.
  factory DeviceTrustSmsCodePayload.fromJson(Map<String, Object?> json) {
    return DeviceTrustSmsCodePayload(
      sent: _readRequiredBool(json, 'sent'),
      expiresIn: _readRequiredInt(json, 'expiresIn'),
      retryAfter: _readRequiredInt(json, 'retryAfter'),
      maskedPhone: _readRequiredString(json, 'maskedPhone'),
      debugCode: _readOptionalString(json, 'debugCode') ?? '',
    );
  }
}

/// Result returned after remotely signing out another account device.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class IdentityDeviceRevocationPayload {
  const IdentityDeviceRevocationPayload({
    required this.deviceId,
    required this.refreshSessionsRevoked,
  });

  final String deviceId;
  final int refreshSessionsRevoked;

  /// Builds a remote revocation result from the backend response.
  factory IdentityDeviceRevocationPayload.fromJson(Map<String, Object?> json) {
    return IdentityDeviceRevocationPayload(
      deviceId: _readRequiredString(json, 'deviceId'),
      refreshSessionsRevoked: _readRequiredInt(json, 'refreshSessionsRevoked'),
    );
  }
}

/// Phone SMS verification code payload returned by the identity service.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class PhoneSmsCodePayload {
  const PhoneSmsCodePayload({
    required this.sent,
    required this.expiresIn,
    required this.retryAfter,
    required this.debugCode,
  });

  final bool sent;
  final int expiresIn;
  final int retryAfter;
  final String debugCode;

  /// Builds a phone SMS code payload from the standard backend data object.
  factory PhoneSmsCodePayload.fromJson(Map<String, Object?> json) {
    return PhoneSmsCodePayload(
      sent: _readRequiredBool(json, 'sent'),
      expiresIn: _readRequiredInt(json, 'expiresIn'),
      retryAfter: _readRequiredInt(json, 'retryAfter'),
      debugCode: _readOptionalString(json, 'debugCode') ?? '',
    );
  }
}

/// Logout payload returned by the identity service.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class IdentityLogoutPayload {
  const IdentityLogoutPayload({
    required this.logoutAccepted,
    required this.refreshTokenRevoked,
    required this.logoutScope,
  });

  final bool logoutAccepted;
  final bool refreshTokenRevoked;
  final String logoutScope;

  /// Builds a logout payload from the standard backend data object.
  factory IdentityLogoutPayload.fromJson(Map<String, Object?> json) {
    return IdentityLogoutPayload(
      logoutAccepted: _readRequiredBool(json, 'logoutAccepted'),
      refreshTokenRevoked: _readRequiredBool(json, 'refreshTokenRevoked'),
      logoutScope: _readRequiredString(json, 'logoutScope'),
    );
  }
}

/// Avatar upload payload returned by the identity service.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class IdentityAvatarUploadPayload {
  const IdentityAvatarUploadPayload({required this.avatarUrl});

  final String avatarUrl;

  /// Builds an avatar upload payload from the standard backend data object.
  factory IdentityAvatarUploadPayload.fromJson(Map<String, Object?> json) {
    return IdentityAvatarUploadPayload(
      avatarUrl: _readRequiredString(json, 'avatarUrl'),
    );
  }
}

String _readRequiredString(Map<String, Object?> json, String key) {
  final value = json[key];
  if (value is String) {
    return value;
  }
  throw IdentityAuthApiException('Identity response field "$key" is invalid.');
}

String? _readOptionalString(Map<String, Object?> json, String key) {
  final value = json[key];
  if (value == null) {
    return null;
  }
  if (value is String) {
    return value;
  }
  throw IdentityAuthApiException('Identity response field "$key" is invalid.');
}

bool _readRequiredBool(Map<String, Object?> json, String key) {
  final value = json[key];
  if (value is bool) {
    return value;
  }
  throw IdentityAuthApiException('Identity response field "$key" is invalid.');
}

int _readRequiredInt(Map<String, Object?> json, String key) {
  final value = json[key];
  if (value is int) {
    return value;
  }
  if (value is num) {
    return value.toInt();
  }
  throw IdentityAuthApiException('Identity response field "$key" is invalid.');
}

int? _readOptionalInt(Map<String, Object?> json, String key) {
  final value = json[key];
  if (value == null) {
    return null;
  }
  if (value is int) {
    return value;
  }
  if (value is num) {
    return value.toInt();
  }
  throw IdentityAuthApiException('Identity response field "$key" is invalid.');
}

DateTime? _readOptionalDateTime(Map<String, Object?> json, String key) {
  final value = json[key];
  if (value == null) {
    return null;
  }
  if (value is String && value.isNotEmpty) {
    return DateTime.tryParse(value);
  }
  throw IdentityAuthApiException('Identity response field "$key" is invalid.');
}

DateTime _readRequiredDateTime(Map<String, Object?> json, String key) {
  final value = _readOptionalDateTime(json, key);
  if (value != null) {
    return value;
  }
  throw IdentityAuthApiException('Identity response field "$key" is invalid.');
}

List<String> _readStringList(Map<String, Object?> json, String key) {
  final value = json[key];
  if (value == null) {
    return const [];
  }
  if (value is List) {
    return value.whereType<String>().toList(growable: false);
  }
  throw IdentityAuthApiException('Identity response field "$key" is invalid.');
}

/// Exception used when identity authentication data cannot be loaded.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class IdentityAuthApiException implements Exception {
  const IdentityAuthApiException(
    this.message, {
    this.code = 'IDENTITY_REQUEST_FAILED',
    this.statusCode,
  });

  final String message;
  final String code;
  final int? statusCode;

  @override
  String toString() => message;
}

/// Signals that OAuth succeeded but the canonical account still requires phone binding.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class IdentityPhoneBindingRequiredException extends IdentityAuthApiException {
  const IdentityPhoneBindingRequiredException({
    required this.bindingTicket,
    required this.expiresIn,
    required String message,
  }) : super(message);

  final String bindingTicket;
  final int expiresIn;
}
