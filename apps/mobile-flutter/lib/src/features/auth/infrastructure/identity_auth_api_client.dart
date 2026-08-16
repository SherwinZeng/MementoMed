import 'dart:async';
import 'dart:convert';
import 'dart:io';
import 'dart:typed_data';

import '../../../core/network/memento_gateway_endpoint.dart';

part 'dto/identity_auth_payloads.dart';

const _jsonUtf8ContentType = 'application/json; charset=utf-8';

/// API client for Memento Med identity authentication endpoints.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class IdentityAuthApiClient {
  IdentityAuthApiClient({HttpClient? httpClient, Uri? baseUri})
    : _httpClient = httpClient ?? HttpClient(),
      _baseUri = baseUri ?? MementoGatewayEndpoint.resolve();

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

  /// Verifies native Sign in with Apple credentials through the identity service.
  Future<IdentityLoginPayload> loginWithApple({
    required String authorizationCode,
    required String identityToken,
    required String rawNonce,
    String? givenName,
    String? familyName,
    String clientType = 'APP',
    String? deviceId,
    String? deviceName,
    IdentityLocaleHeader localeHeader = IdentityLocaleHeader.simplifiedChinese,
  }) {
    return _postLoginRequest(
      path: '/api/v1/identity/auth/apple/login',
      localeHeader: localeHeader,
      body: {
        'authorizationCode': authorizationCode,
        'identityToken': identityToken,
        'rawNonce': rawNonce,
        'givenName': givenName,
        'familyName': familyName,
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

  /// Simulates an external provider while exercising mandatory phone binding.
  ///
  /// @param provider external provider code
  /// @return authenticated payload or phone binding challenge
  Future<IdentityLoginPayload> loginWithDevelopmentSocialAccount({
    required String provider,
    String clientType = 'APP',
    String? deviceId,
    String? deviceName,
    IdentityLocaleHeader localeHeader = IdentityLocaleHeader.simplifiedChinese,
  }) {
    return _postLoginRequest(
      path: '/api/v1/identity/auth/dev-social-login',
      localeHeader: localeHeader,
      body: {
        'provider': provider,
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
    String purpose = 'LOGIN',
    String? bindingTicket,
    IdentityLocaleHeader localeHeader = IdentityLocaleHeader.simplifiedChinese,
  }) async {
    final data = await _postDataRequest(
      path: '/api/v1/identity/auth/phone/sms-code',
      localeHeader: localeHeader,
      body: {
        'phoneNumber': phoneNumber,
        'slideVerified': slideVerified,
        'purpose': purpose,
        'bindingTicket': bindingTicket,
      },
    );
    return PhoneSmsCodePayload.fromJson(data);
  }

  /// Completes mandatory phone binding after the first social OAuth login.
  ///
  /// @param bindingTicket one-time ticket returned by the social login endpoint
  /// @param phoneNumber phone number verified as the canonical account identity
  /// @param verificationCode code sent with binding template 100004
  /// @return authenticated login payload returned by the identity service
  Future<IdentityLoginPayload> completeSocialPhoneBinding({
    required String bindingTicket,
    required String phoneNumber,
    required String verificationCode,
    IdentityLocaleHeader localeHeader = IdentityLocaleHeader.simplifiedChinese,
  }) {
    return _postLoginRequest(
      path: '/api/v1/identity/auth/phone/social-binding',
      localeHeader: localeHeader,
      body: {
        'bindingTicket': bindingTicket,
        'phoneNumber': phoneNumber,
        'verificationCode': verificationCode,
      },
    );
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

  /// Rotates the current refresh token and obtains a replacement token pair.
  ///
  /// @param refreshToken one-time refresh token stored in mobile secure storage
  /// @param deviceId installation identifier bound to the login session
  /// @param localeHeader backend i18n locale header
  /// @return rotated access and refresh token pair
  Future<IdentityTokenRefreshPayload> refreshApplicationTokens({
    required String refreshToken,
    String? deviceId,
    IdentityLocaleHeader localeHeader = IdentityLocaleHeader.simplifiedChinese,
  }) async {
    final requestUri = _baseUri.replace(
      path: '/api/v1/identity/auth/token/refresh',
    );
    final request = await _httpClient
        .postUrl(requestUri)
        .timeout(const Duration(seconds: 3));
    request.headers.set(HttpHeaders.acceptHeader, 'application/json');
    request.headers.set(HttpHeaders.acceptLanguageHeader, localeHeader.value);
    _writeJsonBody(request, {
      'refreshToken': refreshToken,
      'deviceId': deviceId,
    });

    final response = await request.close().timeout(const Duration(seconds: 8));
    final responseBody = await response.transform(utf8.decoder).join();
    final decodedBody = _decodeResponseBody(responseBody);
    if (response.statusCode < 200 || response.statusCode >= 300) {
      throw _buildApiFailure(decodedBody, response.statusCode);
    }
    final data = decodedBody['data'];
    if (data is! Map) {
      throw const IdentityAuthApiException(
        'Identity token refresh response does not contain a data object.',
      );
    }
    return IdentityTokenRefreshPayload.fromJson(
      Map<String, Object?>.from(data),
      timestamp: _parseTimestamp(decodedBody['timestamp']),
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
      throw _buildApiFailure(decodedBody, response.statusCode);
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

  /// Revises the current account nickname and medical learner attributes.
  ///
  /// @param accessToken Memento Med access token issued by the identity service
  /// @param displayName user-facing account nickname
  /// @param clinicalTrainingStage stable clinical training stage code
  /// @param primaryDepartment stable primary medical department code
  /// @return refreshed account profile returned by the identity service
  Future<IdentityAccountProfilePayload> updateCurrentAccountProfile({
    required String accessToken,
    required String displayName,
    required String clinicalTrainingStage,
    required String primaryDepartment,
    IdentityLocaleHeader localeHeader = IdentityLocaleHeader.simplifiedChinese,
  }) async {
    final data = await _putDataRequest(
      path: '/api/v1/identity/account/profile',
      localeHeader: localeHeader,
      accessToken: accessToken,
      body: {
        'displayName': displayName,
        'clinicalTrainingStage': clinicalTrainingStage,
        'primaryDepartment': primaryDepartment,
      },
    );
    return IdentityAccountProfilePayload.fromJson(data);
  }

  /// Lists active login devices for a trusted current device.
  Future<List<IdentityDevicePayload>> getAccountDevices({
    required String accessToken,
    IdentityLocaleHeader localeHeader = IdentityLocaleHeader.simplifiedChinese,
  }) async {
    final data = await _getDataListRequest(
      path: '/api/v1/identity/account/devices',
      localeHeader: localeHeader,
      accessToken: accessToken,
    );
    return data
        .whereType<Map>()
        .map(
          (item) =>
              IdentityDevicePayload.fromJson(Map<String, Object?>.from(item)),
        )
        .toList(growable: false);
  }

  /// Sends current-phone verification before trusting this device.
  Future<DeviceTrustSmsCodePayload> sendCurrentDeviceTrustSmsCode({
    required String accessToken,
    required bool slideVerified,
    IdentityLocaleHeader localeHeader = IdentityLocaleHeader.simplifiedChinese,
  }) async {
    final data = await _postDataRequest(
      path: '/api/v1/identity/account/devices/current/trust/sms-code',
      localeHeader: localeHeader,
      accessToken: accessToken,
      body: {'slideVerified': slideVerified},
    );
    return DeviceTrustSmsCodePayload.fromJson(data);
  }

  /// Confirms current-phone ownership and trusts this device.
  Future<IdentityDevicePayload> trustCurrentDevice({
    required String accessToken,
    required String verificationCode,
    IdentityLocaleHeader localeHeader = IdentityLocaleHeader.simplifiedChinese,
  }) async {
    final data = await _postDataRequest(
      path: '/api/v1/identity/account/devices/current/trust',
      localeHeader: localeHeader,
      accessToken: accessToken,
      body: {'verificationCode': verificationCode},
    );
    return IdentityDevicePayload.fromJson(data);
  }

  /// Remotely signs another account device out.
  Future<IdentityDeviceRevocationPayload> revokeAccountDevice({
    required String accessToken,
    required String deviceId,
    IdentityLocaleHeader localeHeader = IdentityLocaleHeader.simplifiedChinese,
  }) async {
    final data = await _deleteDataRequest(
      path: '/api/v1/identity/account/devices/${Uri.encodeComponent(deviceId)}',
      localeHeader: localeHeader,
      accessToken: accessToken,
    );
    return IdentityDeviceRevocationPayload.fromJson(data);
  }

  /// Exchanges provider OAuth authorization for an authenticated binding ticket.
  Future<AccountSocialAuthorizationPayload> authorizeAccountSocialBinding({
    required String accessToken,
    required String provider,
    required String authorizationCode,
    bool developmentSimulation = true,
    String? identityToken,
    String? rawNonce,
    String? givenName,
    String? familyName,
    IdentityLocaleHeader localeHeader = IdentityLocaleHeader.simplifiedChinese,
  }) async {
    final data = await _postDataRequest(
      path: '/api/v1/identity/account/social-bindings/authorization',
      localeHeader: localeHeader,
      accessToken: accessToken,
      body: {
        'provider': provider,
        'authorizationCode': authorizationCode,
        'developmentSimulation': developmentSimulation,
        'identityToken': identityToken,
        'rawNonce': rawNonce,
        'givenName': givenName,
        'familyName': familyName,
      },
    );
    return AccountSocialAuthorizationPayload.fromJson(data);
  }

  /// Sends current-phone verification after provider authorization.
  Future<PhoneSmsCodePayload> sendAccountSocialBindingSmsCode({
    required String accessToken,
    required String bindingTicket,
    required bool slideVerified,
    IdentityLocaleHeader localeHeader = IdentityLocaleHeader.simplifiedChinese,
  }) async {
    final data = await _postDataRequest(
      path: '/api/v1/identity/account/social-bindings/sms-code',
      localeHeader: localeHeader,
      accessToken: accessToken,
      body: {'bindingTicket': bindingTicket, 'slideVerified': slideVerified},
    );
    return PhoneSmsCodePayload.fromJson(data);
  }

  /// Confirms current-phone ownership and persists a bind or rebind operation.
  Future<AccountSocialBindingPayload> confirmAccountSocialBinding({
    required String accessToken,
    required String bindingTicket,
    required String verificationCode,
    IdentityLocaleHeader localeHeader = IdentityLocaleHeader.simplifiedChinese,
  }) async {
    final data = await _postDataRequest(
      path: '/api/v1/identity/account/social-bindings/confirm',
      localeHeader: localeHeader,
      accessToken: accessToken,
      body: {
        'bindingTicket': bindingTicket,
        'verificationCode': verificationCode,
      },
    );
    return AccountSocialBindingPayload.fromJson(data);
  }

  /// Uploads a new account avatar through the authenticated identity endpoint.
  ///
  /// @param accessToken Memento Med access token
  /// @param fileBytes selected avatar image bytes
  /// @param fileName local file name used for multipart metadata
  /// @param localeHeader backend i18n locale header
  /// @return uploaded avatar payload
  Future<IdentityAvatarUploadPayload> uploadCurrentAccountAvatar({
    required String accessToken,
    required Uint8List fileBytes,
    required String fileName,
    IdentityLocaleHeader localeHeader = IdentityLocaleHeader.simplifiedChinese,
  }) async {
    if (accessToken.trim().isEmpty) {
      throw const IdentityAuthApiException('Identity access token is empty.');
    }
    if (fileBytes.isEmpty) {
      throw const IdentityAuthApiException('Avatar image is empty.');
    }

    final boundary =
        'memento-med-avatar-${DateTime.now().microsecondsSinceEpoch}';
    final requestUri = _baseUri.replace(
      path: '/api/v1/identity/account/avatar',
    );
    final request = await _httpClient
        .postUrl(requestUri)
        .timeout(const Duration(seconds: 3));
    request.headers.set(HttpHeaders.acceptHeader, 'application/json');
    request.headers.set(HttpHeaders.acceptLanguageHeader, localeHeader.value);
    request.headers.set(HttpHeaders.authorizationHeader, 'Bearer $accessToken');
    request.headers.set(
      HttpHeaders.contentTypeHeader,
      'multipart/form-data; boundary=$boundary',
    );

    final safeFileName = _sanitizeMultipartFileName(fileName);
    request.add(
      utf8.encode(
        '--$boundary\r\n'
        'Content-Disposition: form-data; name="file"; filename="$safeFileName"\r\n'
        'Content-Type: ${_resolveAvatarContentType(safeFileName)}\r\n\r\n',
      ),
    );
    request.add(fileBytes);
    request.add(utf8.encode('\r\n--$boundary--\r\n'));

    final response = await request.close().timeout(const Duration(seconds: 30));
    final responseBody = await response.transform(utf8.decoder).join();
    final decodedBody = _decodeResponseBody(responseBody);
    if (response.statusCode < 200 || response.statusCode >= 300) {
      throw _buildApiFailure(decodedBody, response.statusCode);
    }
    final data = decodedBody['data'];
    if (data is! Map) {
      throw const IdentityAuthApiException(
        'Identity avatar response does not contain a data object.',
      );
    }
    return IdentityAvatarUploadPayload.fromJson(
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
    request.headers.set(HttpHeaders.acceptLanguageHeader, localeHeader.value);
    _writeJsonBody(request, body);

    final response = await request.close().timeout(const Duration(seconds: 8));
    final responseBody = await response.transform(utf8.decoder).join();
    final decodedBody = _decodeResponseBody(responseBody);

    if (response.statusCode < 200 || response.statusCode >= 300) {
      throw _buildApiFailure(decodedBody, response.statusCode);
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
    request.headers.set(HttpHeaders.acceptLanguageHeader, localeHeader.value);
    if (accessToken != null && accessToken.trim().isNotEmpty) {
      request.headers.set(
        HttpHeaders.authorizationHeader,
        'Bearer $accessToken',
      );
    }
    _writeJsonBody(request, body);

    final response = await request.close().timeout(const Duration(seconds: 8));
    final responseBody = await response.transform(utf8.decoder).join();
    final decodedBody = _decodeResponseBody(responseBody);

    if (response.statusCode < 200 || response.statusCode >= 300) {
      throw _buildApiFailure(decodedBody, response.statusCode);
    }

    final data = decodedBody['data'];
    if (data is! Map) {
      throw const IdentityAuthApiException(
        'Identity API response does not contain a data object.',
      );
    }

    return Map<String, Object?>.from(data);
  }

  Future<Map<String, Object?>> _putDataRequest({
    required String path,
    required IdentityLocaleHeader localeHeader,
    required String accessToken,
    required Map<String, Object?> body,
  }) async {
    final request = await _httpClient
        .putUrl(_baseUri.replace(path: path))
        .timeout(const Duration(seconds: 3));
    _applyAuthenticatedHeaders(request, localeHeader, accessToken);
    _writeJsonBody(request, body);
    final decodedBody = await _readJsonResponse(request);
    final data = decodedBody['data'];
    if (data is! Map) {
      throw const IdentityAuthApiException(
        'Identity API response does not contain a data object.',
      );
    }
    return Map<String, Object?>.from(data);
  }

  Future<List<Object?>> _getDataListRequest({
    required String path,
    required IdentityLocaleHeader localeHeader,
    required String accessToken,
  }) async {
    final request = await _httpClient
        .getUrl(_baseUri.replace(path: path))
        .timeout(const Duration(seconds: 3));
    _applyAuthenticatedHeaders(request, localeHeader, accessToken);
    final decodedBody = await _readJsonResponse(request);
    final data = decodedBody['data'];
    if (data is! List) {
      throw const IdentityAuthApiException(
        'Identity API response does not contain a data list.',
      );
    }
    return List<Object?>.from(data);
  }

  Future<Map<String, Object?>> _deleteDataRequest({
    required String path,
    required IdentityLocaleHeader localeHeader,
    required String accessToken,
  }) async {
    final request = await _httpClient
        .deleteUrl(_baseUri.replace(path: path))
        .timeout(const Duration(seconds: 3));
    _applyAuthenticatedHeaders(request, localeHeader, accessToken);
    final decodedBody = await _readJsonResponse(request);
    final data = decodedBody['data'];
    if (data is! Map) {
      throw const IdentityAuthApiException(
        'Identity API response does not contain a data object.',
      );
    }
    return Map<String, Object?>.from(data);
  }

  void _applyAuthenticatedHeaders(
    HttpClientRequest request,
    IdentityLocaleHeader localeHeader,
    String accessToken,
  ) {
    request.headers.set(HttpHeaders.acceptHeader, 'application/json');
    request.headers.set(HttpHeaders.acceptLanguageHeader, localeHeader.value);
    request.headers.set(HttpHeaders.authorizationHeader, 'Bearer $accessToken');
  }

  void _writeJsonBody(HttpClientRequest request, Map<String, Object?> body) {
    final encodedBody = utf8.encode(jsonEncode(body));
    request.headers.set(HttpHeaders.contentTypeHeader, _jsonUtf8ContentType);
    request.contentLength = encodedBody.length;
    request.add(encodedBody);
  }

  Future<Map<String, Object?>> _readJsonResponse(
    HttpClientRequest request,
  ) async {
    final response = await request.close().timeout(const Duration(seconds: 8));
    final responseBody = await response.transform(utf8.decoder).join();
    final decodedBody = _decodeResponseBody(responseBody);
    if (response.statusCode < 200 || response.statusCode >= 300) {
      throw _buildApiFailure(decodedBody, response.statusCode);
    }
    return decodedBody;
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

  IdentityAuthApiException _buildApiFailure(
    Map<String, Object?> decodedBody,
    int statusCode,
  ) {
    final rawCode = decodedBody['code'];
    final code = rawCode is String && rawCode.trim().isNotEmpty
        ? rawCode.trim()
        : 'IDENTITY_REQUEST_FAILED';
    final message = decodedBody['message'];
    final diagnosticMessage = message is String && message.trim().isNotEmpty
        ? message.trim()
        : 'Identity API failed with HTTP $statusCode.';
    return IdentityAuthApiException(
      diagnosticMessage,
      code: code,
      statusCode: statusCode,
    );
  }

  DateTime? _parseTimestamp(Object? rawTimestamp) {
    if (rawTimestamp is! String || rawTimestamp.isEmpty) {
      return null;
    }
    return DateTime.tryParse(rawTimestamp);
  }

  String _sanitizeMultipartFileName(String fileName) {
    final extension = fileName.toLowerCase().endsWith('.png')
        ? 'png'
        : fileName.toLowerCase().endsWith('.webp')
        ? 'webp'
        : 'jpg';
    return 'memento-avatar.$extension';
  }

  String _resolveAvatarContentType(String fileName) {
    if (fileName.endsWith('.png')) {
      return 'image/png';
    }
    if (fileName.endsWith('.webp')) {
      return 'image/webp';
    }
    return 'image/jpeg';
  }
}
