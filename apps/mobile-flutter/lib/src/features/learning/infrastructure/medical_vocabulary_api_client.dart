import 'dart:async';
import 'dart:convert';
import 'dart:io';

import '../../../core/network/memento_gateway_endpoint.dart';
import '../domain/entities/department_vocabulary_page.dart';
import 'memory_algorithm_api_client.dart';

/// API client for department vocabulary browsing.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class MedicalVocabularyApiClient {
  MedicalVocabularyApiClient({
    required this.accessTokenProvider,
    HttpClient? httpClient,
    Uri? baseUri,
  }) : _httpClient = httpClient ?? HttpClient(),
       _baseUri = baseUri ?? MementoGatewayEndpoint.resolve();

  final AccessTokenProvider accessTokenProvider;
  final HttpClient _httpClient;
  final Uri _baseUri;

  /// Loads the complete ordered department catalog used by vocabulary plans.
  Future<List<MedicalVocabularyDepartment>> listDepartments({
    LocaleHeader localeHeader = LocaleHeader.simplifiedChinese,
  }) async {
    var accessToken = await _resolveAccessToken();
    var response = await _sendDepartmentRequest(
      accessToken: accessToken,
      localeHeader: localeHeader,
    );
    if (response.statusCode == HttpStatus.unauthorized) {
      await response.drain<void>();
      accessToken = await _resolveAccessToken(forceRefresh: true);
      response = await _sendDepartmentRequest(
        accessToken: accessToken,
        localeHeader: localeHeader,
      );
    }
    final responseBody = await response.transform(utf8.decoder).join();
    if (response.statusCode == HttpStatus.unauthorized) {
      throw MedicalVocabularyApiException(
        'The gateway rejected the renewed access token.',
        failure: MedicalVocabularyApiFailure.authenticationRequired,
        statusCode: response.statusCode,
      );
    }
    if (response.statusCode < 200 || response.statusCode >= 300) {
      throw MedicalVocabularyApiException(
        'Vocabulary API failed with HTTP ${response.statusCode}.',
        statusCode: response.statusCode,
      );
    }
    final decodedBody = jsonDecode(responseBody);
    final data = decodedBody is Map ? decodedBody['data'] : null;
    if (data is! List) {
      throw const MedicalVocabularyApiException(
        'Vocabulary API response does not contain a department list.',
        failure: MedicalVocabularyApiFailure.invalidResponse,
      );
    }
    return data
        .whereType<Map>()
        .map(
          (item) => MedicalVocabularyDepartment.fromJson(
            Map<String, Object?>.from(item),
          ),
        )
        .where((department) => department.code.isNotEmpty)
        .toList(growable: false);
  }

  /// Loads one page of medical vocabulary terms for the selected department.
  Future<DepartmentVocabularyTermPage> listDepartmentTerms({
    required String departmentCode,
    int pageSize = 100,
    String pageToken = '',
    LocaleHeader localeHeader = LocaleHeader.simplifiedChinese,
  }) async {
    var accessToken = await _resolveAccessToken();
    if (accessToken.isEmpty) {
      throw const MedicalVocabularyApiException(
        'Authentication is required to load vocabulary terms.',
        failure: MedicalVocabularyApiFailure.authenticationRequired,
      );
    }

    var response = await _sendListRequest(
      accessToken: accessToken,
      departmentCode: departmentCode,
      pageSize: pageSize,
      pageToken: pageToken,
      localeHeader: localeHeader,
    );
    if (response.statusCode == HttpStatus.unauthorized) {
      await response.drain<void>();
      accessToken = await _resolveAccessToken(forceRefresh: true);
      if (accessToken.isEmpty) {
        throw const MedicalVocabularyApiException(
          'Authentication is required to load vocabulary terms.',
          failure: MedicalVocabularyApiFailure.authenticationRequired,
        );
      }
      response = await _sendListRequest(
        accessToken: accessToken,
        departmentCode: departmentCode,
        pageSize: pageSize,
        pageToken: pageToken,
        localeHeader: localeHeader,
      );
    }
    final responseBody = await response.transform(utf8.decoder).join();

    if (response.statusCode == HttpStatus.unauthorized) {
      throw MedicalVocabularyApiException(
        'The gateway rejected the renewed access token.',
        failure: MedicalVocabularyApiFailure.authenticationRequired,
        statusCode: response.statusCode,
      );
    }

    if (response.statusCode < 200 || response.statusCode >= 300) {
      throw MedicalVocabularyApiException(
        'Vocabulary API failed with HTTP ${response.statusCode}.',
        failure: MedicalVocabularyApiFailure.serverUnavailable,
        statusCode: response.statusCode,
      );
    }

    final decodedBody = jsonDecode(responseBody);
    if (decodedBody is! Map<String, Object?>) {
      throw const MedicalVocabularyApiException(
        'Vocabulary API returned an invalid response body.',
        failure: MedicalVocabularyApiFailure.invalidResponse,
      );
    }

    final data = decodedBody['data'];
    if (data is! Map<String, Object?>) {
      throw const MedicalVocabularyApiException(
        'Vocabulary API response does not contain a page object.',
        failure: MedicalVocabularyApiFailure.invalidResponse,
      );
    }

    return DepartmentVocabularyTermPage.fromJson(data);
  }

  Future<String> _resolveAccessToken({bool forceRefresh = false}) async {
    try {
      return (await accessTokenProvider(forceRefresh: forceRefresh)).trim();
    } catch (_) {
      throw const MedicalVocabularyApiException(
        'Authentication is required to load vocabulary terms.',
        failure: MedicalVocabularyApiFailure.authenticationRequired,
      );
    }
  }

  Future<HttpClientResponse> _sendListRequest({
    required String accessToken,
    required String departmentCode,
    required int pageSize,
    required String pageToken,
    required LocaleHeader localeHeader,
  }) async {
    final queryParameters = <String, String>{
      'departmentCode': departmentCode,
      'pageSize': '$pageSize',
      if (pageToken.isNotEmpty) 'pageToken': pageToken,
    };
    final requestUri = _baseUri.replace(
      path: '/api/v1/medical-education/vocabulary/terms/page',
      queryParameters: queryParameters,
    );
    final request = await _httpClient
        .getUrl(requestUri)
        .timeout(const Duration(seconds: 3));
    request.headers.set(HttpHeaders.acceptHeader, 'application/json');
    request.headers.set(HttpHeaders.acceptLanguageHeader, localeHeader.value);
    request.headers.set(HttpHeaders.authorizationHeader, 'Bearer $accessToken');

    return request.close().timeout(const Duration(seconds: 5));
  }

  Future<HttpClientResponse> _sendDepartmentRequest({
    required String accessToken,
    required LocaleHeader localeHeader,
  }) async {
    final requestUri = _baseUri.replace(
      path: '/api/v1/medical-education/vocabulary/departments',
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

/// Failure category returned by the vocabulary gateway client.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
enum MedicalVocabularyApiFailure {
  authenticationRequired,
  serverUnavailable,
  invalidResponse,
}

/// Exception used when department vocabulary data cannot be loaded.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class MedicalVocabularyApiException implements Exception {
  const MedicalVocabularyApiException(
    this.message, {
    this.failure = MedicalVocabularyApiFailure.serverUnavailable,
    this.statusCode,
  });

  final String message;
  final MedicalVocabularyApiFailure failure;
  final int? statusCode;

  /// Whether the learner must sign in before retrying the request.
  bool get authenticationRequired =>
      failure == MedicalVocabularyApiFailure.authenticationRequired;

  @override
  String toString() => message;
}
