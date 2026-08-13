import 'dart:async';
import 'dart:convert';
import 'dart:io';

import '../domain/entities/memory_algorithm_option.dart';

/// API client for querying backend-supported memory scheduling algorithms.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class MemoryAlgorithmApiClient {
  MemoryAlgorithmApiClient({HttpClient? httpClient, Uri? baseUri})
    : _httpClient = httpClient ?? HttpClient(),
      _baseUri = baseUri ?? _defaultBaseUri();

  final HttpClient _httpClient;
  final Uri _baseUri;

  /// Lists memory algorithms exposed by the medical education service.
  Future<List<MemoryAlgorithmOption>> listSupportedAlgorithms({
    LocaleHeader localeHeader = LocaleHeader.simplifiedChinese,
  }) async {
    final requestUri = _baseUri.replace(
      path: '/api/v1/medical-education/practice/memory-algorithms',
    );
    final request = await _httpClient
        .getUrl(requestUri)
        .timeout(const Duration(seconds: 3));
    request.headers.set(HttpHeaders.acceptHeader, 'application/json');
    request.headers.set(HttpHeaders.acceptLanguageHeader, localeHeader.value);

    final response = await request.close().timeout(const Duration(seconds: 5));
    final responseBody = await response.transform(utf8.decoder).join();

    if (response.statusCode < 200 || response.statusCode >= 300) {
      throw MemoryAlgorithmApiException(
        'Memory algorithm API failed with HTTP ${response.statusCode}.',
      );
    }

    final decodedBody = jsonDecode(responseBody);
    if (decodedBody is! Map<String, Object?>) {
      throw const MemoryAlgorithmApiException(
        'Memory algorithm API returned an invalid response body.',
      );
    }

    final data = decodedBody['data'];
    if (data is! List) {
      throw const MemoryAlgorithmApiException(
        'Memory algorithm API response does not contain a data list.',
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
}

Uri _defaultBaseUri() {
  if (Platform.isAndroid) {
    return Uri.parse('http://10.0.2.2:8201');
  }
  return Uri.parse('http://localhost:8201');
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
  const MemoryAlgorithmApiException(this.message);

  final String message;

  @override
  String toString() => message;
}
