import 'dart:async';
import 'dart:convert';
import 'dart:io';

/// API client for Memento Med identity authentication endpoints.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class IdentityAuthApiClient {
  IdentityAuthApiClient({HttpClient? httpClient, Uri? baseUri})
    : _httpClient = httpClient ?? HttpClient(),
      _baseUri = baseUri ?? _defaultBaseUri();

  final HttpClient _httpClient;
  final Uri _baseUri;

  /// Exchanges an Alipay sandbox authorization code for Memento Med tokens.
  ///
  /// @param authorizationCode authorization code returned by Alipay SDK
  /// @param clientType client surface that requested login
  /// @param deviceId optional local installation identifier
  /// @param deviceName optional human-readable device name
  /// @param localeHeader backend i18n locale header
  /// @return authenticated login payload returned by the identity service
  Future<IdentityLoginPayload> loginWithAlipaySandboxCode({
    required String authorizationCode,
    String clientType = 'APP',
    String? deviceId,
    String? deviceName,
    IdentityLocaleHeader localeHeader = IdentityLocaleHeader.simplifiedChinese,
  }) async {
    return _postLoginRequest(
      path: '/api/v1/identity/auth/alipay/sandbox-login',
      localeHeader: localeHeader,
      body: {
        'authorizationCode': authorizationCode,
        'clientType': clientType,
        'deviceId': deviceId,
        'deviceName': deviceName,
      },
    );
  }

  /// Issues development login tokens for simulator integration.
  ///
  /// @param clientType client surface that requested login
  /// @param deviceId optional local installation identifier
  /// @param deviceName optional human-readable device name
  /// @param localeHeader backend i18n locale header
  /// @return authenticated login payload returned by the identity service
  Future<IdentityLoginPayload> loginWithDevelopmentAccount({
    String clientType = 'APP',
    String? deviceId,
    String? deviceName,
    IdentityLocaleHeader localeHeader = IdentityLocaleHeader.simplifiedChinese,
  }) async {
    return _postLoginRequest(
      path: '/api/v1/identity/auth/dev-login',
      localeHeader: localeHeader,
      body: {
        'clientType': clientType,
        'deviceId': deviceId,
        'deviceName': deviceName,
      },
    );
  }

  /// Sends a phone SMS verification code after mobile slide verification.
  ///
  /// @param phoneNumber phone number entered by the learner
  /// @param slideVerified whether the mobile slide verification succeeded
  /// @param localeHeader backend i18n locale header
  /// @return SMS verification code send payload
  Future<PhoneSmsCodePayload> sendPhoneSmsCode({
    required String phoneNumber,
    required bool slideVerified,
    IdentityLocaleHeader localeHeader = IdentityLocaleHeader.simplifiedChinese,
  }) async {
    final data = await _postDataRequest(
      path: '/api/v1/identity/auth/phone/sms-code',
      localeHeader: localeHeader,
      body: {'phoneNumber': phoneNumber, 'slideVerified': slideVerified},
    );
    return PhoneSmsCodePayload.fromJson(data);
  }

  /// Exchanges a phone SMS verification code for Memento Med tokens.
  ///
  /// @param phoneNumber phone number entered by the learner
  /// @param verificationCode SMS verification code received by the learner
  /// @param clientType client surface that requested login
  /// @param deviceId optional local installation identifier
  /// @param deviceName optional human-readable device name
  /// @param localeHeader backend i18n locale header
  /// @return authenticated login payload returned by the identity service
  Future<IdentityLoginPayload> loginWithPhoneSmsCode({
    required String phoneNumber,
    required String verificationCode,
    String clientType = 'APP',
    String? deviceId,
    String? deviceName,
    IdentityLocaleHeader localeHeader = IdentityLocaleHeader.simplifiedChinese,
  }) async {
    return _postLoginRequest(
      path: '/api/v1/identity/auth/phone/login',
      localeHeader: localeHeader,
      body: {
        'phoneNumber': phoneNumber,
        'verificationCode': verificationCode,
        'clientType': clientType,
        'deviceId': deviceId,
        'deviceName': deviceName,
      },
    );
  }

  /// Loads the current account profile after the access token is issued.
  ///
  /// @param accessToken Memento Med access token issued by the identity service
  /// @param localeHeader backend i18n locale header
  /// @return current account profile payload returned by the identity service
  Future<IdentityAccountProfilePayload> getCurrentAccountProfile({
    required String accessToken,
    IdentityLocaleHeader localeHeader = IdentityLocaleHeader.simplifiedChinese,
  }) async {
    if (accessToken.trim().isEmpty) {
      throw const IdentityAuthApiException('Identity access token is empty.');
    }

    final requestUri = _baseUri.replace(
      path: '/api/v1/identity/account/profile',
    );
    final request = await _httpClient
        .getUrl(requestUri)
        .timeout(const Duration(seconds: 3));
    request.headers.set(HttpHeaders.acceptHeader, 'application/json');
    request.headers.set(HttpHeaders.acceptLanguageHeader, localeHeader.value);
    request.headers.set(HttpHeaders.authorizationHeader, 'Bearer $accessToken');

    final response = await request.close().timeout(const Duration(seconds: 8));
    final responseBody = await response.transform(utf8.decoder).join();
    final decodedBody = _decodeResponseBody(responseBody);

    if (response.statusCode < 200 || response.statusCode >= 300) {
      throw IdentityAuthApiException(
        _resolveFailureMessage(decodedBody, response.statusCode),
      );
    }

    final data = decodedBody['data'];
    if (data is! Map) {
      throw const IdentityAuthApiException(
        'Identity account profile response does not contain a data object.',
      );
    }

    return IdentityAccountProfilePayload.fromJson(
      Map<String, Object?>.from(data),
    );
  }

  /// Revokes the current refresh token on the identity service.
  ///
  /// @param refreshToken raw Memento Med refresh token from the local session
  /// @param accessToken Memento Med access token for authenticating the logout request
  /// @param logoutScope logout scope requested by the client
  /// @param localeHeader backend i18n locale header
  /// @return logout payload returned by the identity service
  Future<IdentityLogoutPayload> logout({
    required String refreshToken,
    required String accessToken,
    String logoutScope = 'CURRENT_DEVICE',
    IdentityLocaleHeader localeHeader = IdentityLocaleHeader.simplifiedChinese,
  }) async {
    final data = await _postDataRequest(
      path: '/api/v1/identity/auth/logout',
      localeHeader: localeHeader,
      accessToken: accessToken,
      body: {'refreshToken': refreshToken, 'logoutScope': logoutScope},
    );
    return IdentityLogoutPayload.fromJson(data);
  }

  Future<IdentityLoginPayload> _postLoginRequest({
    required String path,
    required IdentityLocaleHeader localeHeader,
    required Map<String, Object?> body,
  }) async {
    final requestUri = _baseUri.replace(path: path);
    final request = await _httpClient
        .postUrl(requestUri)
        .timeout(const Duration(seconds: 3));
    request.headers.set(HttpHeaders.acceptHeader, 'application/json');
    request.headers.set(HttpHeaders.contentTypeHeader, 'application/json');
    request.headers.set(HttpHeaders.acceptLanguageHeader, localeHeader.value);
    request.write(jsonEncode(body));

    final response = await request.close().timeout(const Duration(seconds: 8));
    final responseBody = await response.transform(utf8.decoder).join();
    final decodedBody = _decodeResponseBody(responseBody);

    if (response.statusCode < 200 || response.statusCode >= 300) {
      throw IdentityAuthApiException(
        _resolveFailureMessage(decodedBody, response.statusCode),
      );
    }

    final data = decodedBody['data'];
    if (data is! Map) {
      throw const IdentityAuthApiException(
        'Identity login response does not contain a data object.',
      );
    }

    return IdentityLoginPayload.fromJson(
      Map<String, Object?>.from(data),
      timestamp: _parseTimestamp(decodedBody['timestamp']),
    );
  }

  Future<Map<String, Object?>> _postDataRequest({
    required String path,
    required IdentityLocaleHeader localeHeader,
    required Map<String, Object?> body,
    String? accessToken,
  }) async {
    final requestUri = _baseUri.replace(path: path);
    final request = await _httpClient
        .postUrl(requestUri)
        .timeout(const Duration(seconds: 3));
    request.headers.set(HttpHeaders.acceptHeader, 'application/json');
    request.headers.set(HttpHeaders.contentTypeHeader, 'application/json');
    request.headers.set(HttpHeaders.acceptLanguageHeader, localeHeader.value);
    if (accessToken != null && accessToken.trim().isNotEmpty) {
      request.headers.set(
        HttpHeaders.authorizationHeader,
        'Bearer $accessToken',
      );
    }
    request.write(jsonEncode(body));

    final response = await request.close().timeout(const Duration(seconds: 8));
    final responseBody = await response.transform(utf8.decoder).join();
    final decodedBody = _decodeResponseBody(responseBody);

    if (response.statusCode < 200 || response.statusCode >= 300) {
      throw IdentityAuthApiException(
        _resolveFailureMessage(decodedBody, response.statusCode),
      );
    }

    final data = decodedBody['data'];
    if (data is! Map) {
      throw const IdentityAuthApiException(
        'Identity API response does not contain a data object.',
      );
    }

    return Map<String, Object?>.from(data);
  }

  Map<String, Object?> _decodeResponseBody(String responseBody) {
    final decodedBody = jsonDecode(responseBody);
    if (decodedBody is! Map) {
      throw const IdentityAuthApiException(
        'Identity login API returned an invalid response body.',
      );
    }
    return Map<String, Object?>.from(decodedBody);
  }

  String _resolveFailureMessage(
    Map<String, Object?> decodedBody,
    int statusCode,
  ) {
    final code = decodedBody['code'];
    final message = decodedBody['message'];
    if (message is String && message.isNotEmpty) {
      return code is String && code.isNotEmpty ? '$code: $message' : message;
    }
    return 'Identity login API failed with HTTP $statusCode.';
  }

  DateTime? _parseTimestamp(Object? rawTimestamp) {
    if (rawTimestamp is! String || rawTimestamp.isEmpty) {
      return null;
    }
    return DateTime.tryParse(rawTimestamp);
  }
}

Uri _defaultBaseUri() {
  if (Platform.isAndroid) {
    return Uri.parse('http://10.0.2.2:10000');
  }
  return Uri.parse('http://localhost:10000');
}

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
    required this.timestamp,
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
  final DateTime timestamp;

  /// Builds a login payload from the standard backend API response data object.
  factory IdentityLoginPayload.fromJson(
    Map<String, Object?> json, {
    DateTime? timestamp,
  }) {
    return IdentityLoginPayload(
      provider: _readRequiredString(json, 'provider'),
      sandbox: _readRequiredBool(json, 'sandbox'),
      publicUserId: _readRequiredString(json, 'publicUserId'),
      providerBound: _readRequiredBool(json, 'providerBound'),
      newUser: _readRequiredBool(json, 'newUser'),
      status: _readRequiredString(json, 'status'),
      statusMessage: _readRequiredString(json, 'statusMessage'),
      applicationTokenIssued: _readRequiredBool(json, 'applicationTokenIssued'),
      tokenType: _readRequiredString(json, 'tokenType'),
      accessToken: _readRequiredString(json, 'accessToken'),
      refreshToken: _readRequiredString(json, 'refreshToken'),
      expiresIn: _readRequiredInt(json, 'expiresIn'),
      refreshExpiresIn: _readRequiredInt(json, 'refreshExpiresIn'),
      timestamp: timestamp ?? DateTime.now(),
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
  const IdentityAuthApiException(this.message);

  final String message;

  @override
  String toString() => message;
}
