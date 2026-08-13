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
  Future<AlipaySandboxLoginPayload> loginWithAlipaySandboxCode({
    required String authorizationCode,
    String clientType = 'APP',
    String? deviceId,
    String? deviceName,
    IdentityLocaleHeader localeHeader = IdentityLocaleHeader.simplifiedChinese,
  }) async {
    final requestUri = _baseUri.replace(
      path: '/api/v1/identity/auth/alipay/sandbox-login',
    );
    final request = await _httpClient
        .postUrl(requestUri)
        .timeout(const Duration(seconds: 3));
    request.headers.set(HttpHeaders.acceptHeader, 'application/json');
    request.headers.set(HttpHeaders.contentTypeHeader, 'application/json');
    request.headers.set(HttpHeaders.acceptLanguageHeader, localeHeader.value);
    request.write(
      jsonEncode({
        'authorizationCode': authorizationCode,
        'clientType': clientType,
        'deviceId': deviceId,
        'deviceName': deviceName,
      }),
    );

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

    return AlipaySandboxLoginPayload.fromJson(
      Map<String, Object?>.from(data),
      timestamp: _parseTimestamp(decodedBody['timestamp']),
    );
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
    return Uri.parse('http://10.0.2.2:8200');
  }
  return Uri.parse('http://localhost:8200');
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

/// Authenticated Alipay sandbox login payload returned by the identity service.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class AlipaySandboxLoginPayload {
  const AlipaySandboxLoginPayload({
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
  factory AlipaySandboxLoginPayload.fromJson(
    Map<String, Object?> json, {
    DateTime? timestamp,
  }) {
    return AlipaySandboxLoginPayload(
      provider: _readString(json, 'provider'),
      sandbox: _readBool(json, 'sandbox'),
      publicUserId: _readString(json, 'publicUserId'),
      providerBound: _readBool(json, 'providerBound'),
      newUser: _readBool(json, 'newUser'),
      status: _readString(json, 'status'),
      statusMessage: _readString(json, 'statusMessage'),
      applicationTokenIssued: _readBool(json, 'applicationTokenIssued'),
      tokenType: _readString(json, 'tokenType'),
      accessToken: _readString(json, 'accessToken'),
      refreshToken: _readString(json, 'refreshToken'),
      expiresIn: _readInt(json, 'expiresIn'),
      refreshExpiresIn: _readInt(json, 'refreshExpiresIn'),
      timestamp: timestamp ?? DateTime.now(),
    );
  }

  static String _readString(Map<String, Object?> json, String key) {
    final value = json[key];
    if (value is String) {
      return value;
    }
    throw IdentityAuthApiException('Identity login field "$key" is invalid.');
  }

  static bool _readBool(Map<String, Object?> json, String key) {
    final value = json[key];
    if (value is bool) {
      return value;
    }
    throw IdentityAuthApiException('Identity login field "$key" is invalid.');
  }

  static int _readInt(Map<String, Object?> json, String key) {
    final value = json[key];
    if (value is int) {
      return value;
    }
    if (value is num) {
      return value.toInt();
    }
    throw IdentityAuthApiException('Identity login field "$key" is invalid.');
  }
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
