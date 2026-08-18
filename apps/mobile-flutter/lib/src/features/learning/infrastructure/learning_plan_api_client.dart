import 'dart:async';
import 'dart:convert';
import 'dart:io';

import '../../../core/network/memento_gateway_endpoint.dart';
import '../domain/entities/learning_plan_preference.dart';
import 'memory_algorithm_api_client.dart';

/// Protected API boundary for the learner's one long-term study plan.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class LearningPlanApiClient {
  LearningPlanApiClient({
    this.accessTokenProvider,
    LearningPlanPreference? initialPreference,
    HttpClient? httpClient,
    Uri? baseUri,
  }) : _preference = initialPreference,
       _httpClient = httpClient ?? HttpClient(),
       _baseUri = baseUri ?? MementoGatewayEndpoint.resolve();

  final AccessTokenProvider? accessTokenProvider;
  final HttpClient _httpClient;
  final Uri _baseUri;
  LearningPlanPreference? _preference;
  bool _remotePlanExists = false;

  /// Loads the authenticated learner's plan from the education service.
  Future<LearningPlanPreference?> loadLearningPlan() async {
    if (accessTokenProvider == null) {
      return _preference;
    }
    final response = await _authenticatedRequest(method: 'GET');
    final data = _readEnvelopeData(response.body);
    if (data == null) {
      _remotePlanExists = false;
      _preference = null;
      return null;
    }
    if (data is! Map) {
      throw const LearningPlanApiException(
        'Study plan API returned an invalid response.',
        failure: LearningPlanApiFailure.invalidResponse,
      );
    }
    _preference = _preferenceFromJson(Map<String, Object?>.from(data));
    _remotePlanExists = true;
    return _preference;
  }

  /// Creates the plan once, then updates the same backend-owned aggregate.
  Future<LearningPlanPreference> saveLearningPlan({
    required int dailyNewCards,
    required Iterable<String> departmentCodes,
  }) async {
    final codes = departmentCodes.toList(growable: false);
    final preference = LearningPlanPreference(
      dailyNewCards: dailyNewCards,
      departmentCodes: codes,
      memoryAlgorithmCode: _preference?.memoryAlgorithmCode ?? 'fsrs',
    );
    if (accessTokenProvider == null) {
      _preference = preference;
      return preference;
    }
    final response = await _authenticatedRequest(
      method: _remotePlanExists ? 'PUT' : 'POST',
      body: {
        'dailyNewWordTarget': dailyNewCards,
        'timeZone': 'Asia/Shanghai',
        'memoryAlgorithmCode': preference.memoryAlgorithmCode,
        'departments': [
          for (var index = 0; index < codes.length; index++)
            {
              'departmentCode': codes[index],
              'preferenceWeight': 1.0,
              'primaryDepartment': index == 0,
            },
        ],
      },
    );
    final data = _readEnvelopeData(response.body);
    if (data is! Map) {
      throw const LearningPlanApiException(
        'Study plan API returned an invalid response.',
        failure: LearningPlanApiFailure.invalidResponse,
      );
    }
    _preference = _preferenceFromJson(
      Map<String, Object?>.from(data),
      fallbackCodes: codes,
    );
    _remotePlanExists = true;
    return _preference!;
  }

  LearningPlanPreference _preferenceFromJson(
    Map<String, Object?> json, {
    Iterable<String> fallbackCodes = const [],
  }) {
    final departments = json['departments'];
    final codes = departments is List
        ? departments
              .whereType<Map>()
              .map((item) => item['departmentCode'])
              .whereType<String>()
              .toList(growable: false)
        : fallbackCodes.toList(growable: false);
    return LearningPlanPreference(
      dailyNewCards: (json['dailyNewWordTarget'] as num?)?.toInt() ?? 50,
      departmentCodes: codes,
      memoryAlgorithmCode: json['memoryAlgorithmCode'] as String? ?? 'fsrs',
    );
  }

  Future<_LearningPlanResponse> _authenticatedRequest({
    required String method,
    Map<String, Object?>? body,
  }) async {
    var token = await _resolveAccessToken();
    var response = await _send(method: method, token: token, body: body);
    if (response.statusCode == HttpStatus.unauthorized) {
      token = await _resolveAccessToken(forceRefresh: true);
      response = await _send(method: method, token: token, body: body);
    }
    if (response.statusCode == HttpStatus.unauthorized) {
      throw const LearningPlanApiException(
        'Authentication is required to configure a study plan.',
        failure: LearningPlanApiFailure.authenticationRequired,
      );
    }
    if (response.statusCode != HttpStatus.ok) {
      throw LearningPlanApiException(
        'Study plan API failed with HTTP ${response.statusCode}.',
        statusCode: response.statusCode,
      );
    }
    return response;
  }

  Future<_LearningPlanResponse> _send({
    required String method,
    required String token,
    Map<String, Object?>? body,
  }) async {
    try {
      final request = await _httpClient
          .openUrl(
            method,
            _baseUri.replace(path: '/api/v1/medical-education/study-plan'),
          )
          .timeout(const Duration(seconds: 4));
      request.headers.set(HttpHeaders.acceptHeader, 'application/json');
      request.headers.set(HttpHeaders.acceptLanguageHeader, 'zh-CN');
      request.headers.set(HttpHeaders.authorizationHeader, 'Bearer $token');
      if (body != null) {
        request.headers.contentType = ContentType.json;
        request.write(jsonEncode(body));
      }
      final response = await request.close().timeout(
        const Duration(seconds: 6),
      );
      return _LearningPlanResponse(
        response.statusCode,
        await response.transform(utf8.decoder).join(),
      );
    } on LearningPlanApiException {
      rethrow;
    } catch (error) {
      throw LearningPlanApiException(
        'Unable to reach the study plan service.',
        cause: error,
      );
    }
  }

  Future<String> _resolveAccessToken({bool forceRefresh = false}) async {
    try {
      final token = await accessTokenProvider!(forceRefresh: forceRefresh);
      if (token.trim().isEmpty) {
        throw const LearningPlanApiException(
          'Authentication is required to configure a study plan.',
          failure: LearningPlanApiFailure.authenticationRequired,
        );
      }
      return token.trim();
    } on LearningPlanApiException {
      rethrow;
    } catch (error) {
      throw LearningPlanApiException(
        'Authentication is required to configure a study plan.',
        failure: LearningPlanApiFailure.authenticationRequired,
        cause: error,
      );
    }
  }

  Object? _readEnvelopeData(String responseBody) {
    try {
      final decoded = jsonDecode(responseBody);
      return decoded is Map ? decoded['data'] : null;
    } catch (_) {
      throw const LearningPlanApiException(
        'Study plan API returned an invalid response.',
        failure: LearningPlanApiFailure.invalidResponse,
      );
    }
  }
}

/// Stable failure category for study-plan requests.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
enum LearningPlanApiFailure {
  authenticationRequired,
  serverUnavailable,
  invalidResponse,
}

/// Exception raised when the study plan cannot be loaded or saved.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class LearningPlanApiException implements Exception {
  const LearningPlanApiException(
    this.message, {
    this.failure = LearningPlanApiFailure.serverUnavailable,
    this.statusCode,
    this.cause,
  });

  final String message;
  final LearningPlanApiFailure failure;
  final int? statusCode;
  final Object? cause;

  bool get authenticationRequired =>
      failure == LearningPlanApiFailure.authenticationRequired;

  @override
  String toString() => message;
}

class _LearningPlanResponse {
  const _LearningPlanResponse(this.statusCode, this.body);

  final int statusCode;
  final String body;
}
