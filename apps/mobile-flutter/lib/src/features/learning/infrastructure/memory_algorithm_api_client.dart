import 'dart:async';
import 'dart:convert';
import 'dart:io';

import '../../../core/network/memento_gateway_endpoint.dart';
import '../domain/entities/memory_algorithm_option.dart';

/// API client for querying backend-supported memory scheduling algorithms.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class MemoryAlgorithmApiClient {
  MemoryAlgorithmApiClient({
    required this.accessTokenProvider,
    HttpClient? httpClient,
    Uri? baseUri,
  }) : _httpClient = httpClient ?? HttpClient(),
       _baseUri = baseUri ?? MementoGatewayEndpoint.resolve();

  final AccessTokenProvider accessTokenProvider;
  final HttpClient _httpClient;
  final Uri _baseUri;

  /// Lists memory algorithms exposed by the medical education service.
  Future<List<MemoryAlgorithmOption>> listSupportedAlgorithms({
    LocaleHeader localeHeader = LocaleHeader.simplifiedChinese,
  }) async {
    var accessToken = await _resolveAccessToken();
    if (accessToken.isEmpty) {
      throw const MemoryAlgorithmApiException(
        'Authentication is required to load memory algorithms.',
        failure: MemoryAlgorithmApiFailure.authenticationRequired,
      );
    }

    var response = await _sendListRequest(accessToken, localeHeader);
    if (response.statusCode == HttpStatus.unauthorized) {
      await response.drain<void>();
      accessToken = await _resolveAccessToken(forceRefresh: true);
      if (accessToken.isEmpty) {
        throw const MemoryAlgorithmApiException(
          'Authentication is required to load memory algorithms.',
          failure: MemoryAlgorithmApiFailure.authenticationRequired,
        );
      }
      response = await _sendListRequest(accessToken, localeHeader);
    }
    final responseBody = await response.transform(utf8.decoder).join();

    if (response.statusCode == HttpStatus.unauthorized) {
      throw MemoryAlgorithmApiException(
        'The gateway rejected the renewed access token.',
        failure: MemoryAlgorithmApiFailure.authenticationRequired,
        statusCode: response.statusCode,
      );
    }

    if (response.statusCode < 200 || response.statusCode >= 300) {
      throw MemoryAlgorithmApiException(
        'Memory algorithm API failed with HTTP ${response.statusCode}.',
        failure: MemoryAlgorithmApiFailure.serverUnavailable,
        statusCode: response.statusCode,
      );
    }

    final decodedBody = jsonDecode(responseBody);
    if (decodedBody is! Map<String, Object?>) {
      throw const MemoryAlgorithmApiException(
        'Memory algorithm API returned an invalid response body.',
        failure: MemoryAlgorithmApiFailure.invalidResponse,
      );
    }

    final data = decodedBody['data'];
    if (data is! List) {
      throw const MemoryAlgorithmApiException(
        'Memory algorithm API response does not contain a data list.',
        failure: MemoryAlgorithmApiFailure.invalidResponse,
      );
    }

    return data
        .whereType<Map>()
        .map(
          (item) =>
              MemoryAlgorithmOption.fromJson(Map<String, Object?>.from(item)),
        )
        .where((option) => option.code.isNotEmpty)
        .toList(growable: false);
  }

  Future<String> _resolveAccessToken({bool forceRefresh = false}) async {
    try {
      return (await accessTokenProvider(forceRefresh: forceRefresh)).trim();
    } catch (_) {
      throw const MemoryAlgorithmApiException(
        'Authentication is required to load memory algorithms.',
        failure: MemoryAlgorithmApiFailure.authenticationRequired,
      );
    }
  }

  Future<HttpClientResponse> _sendListRequest(
    String accessToken,
    LocaleHeader localeHeader,
  ) async {
    final requestUri = _baseUri.replace(
      path: '/api/v1/medical-education/practice/memory-algorithms',
    );
    final request = await _httpClient
        .getUrl(requestUri)
        .timeout(const Duration(seconds: 3));
    request.headers.set(HttpHeaders.acceptHeader, 'application/json');
    request.headers.set(HttpHeaders.acceptLanguageHeader, localeHeader.value);
    request.headers.set(HttpHeaders.authorizationHeader, 'Bearer $accessToken');

    return request.close().timeout(const Duration(seconds: 5));
  }
}

/// Supplies the latest access token when a protected gateway request starts.
typedef AccessTokenProvider = Future<String> Function({bool forceRefresh});

/// Failure category returned by the memory algorithm gateway client.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
enum MemoryAlgorithmApiFailure {
  authenticationRequired,
  serverUnavailable,
  invalidResponse,
}

/// Locale header supported by the backend i18n resolver.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
enum LocaleHeader {
  simplifiedChinese('zh-CN');

  const LocaleHeader(this.value);

  final String value;
}

/// Exception used when memory algorithm API data cannot be loaded.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class MemoryAlgorithmApiException implements Exception {
  const MemoryAlgorithmApiException(
    this.message, {
    this.failure = MemoryAlgorithmApiFailure.serverUnavailable,
    this.statusCode,
  });

  final String message;
  final MemoryAlgorithmApiFailure failure;
  final int? statusCode;

  /// Whether the learner must sign in before retrying the request.
  bool get authenticationRequired =>
      failure == MemoryAlgorithmApiFailure.authenticationRequired;

  @override
  String toString() => message;
}
