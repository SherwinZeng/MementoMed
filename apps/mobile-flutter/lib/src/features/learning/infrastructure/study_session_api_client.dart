import 'dart:async';
import 'dart:convert';
import 'dart:io';

import '../../../core/network/memento_gateway_endpoint.dart';
import '../domain/entities/study_feedback_outbox_snapshot.dart';
import '../domain/entities/study_session_snapshot.dart';
import '../domain/study_session_gateway.dart';
import 'memory_algorithm_api_client.dart';

/// Gateway-backed implementation of the daily study-session port.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class StudySessionApiClient implements StudySessionGateway {
  StudySessionApiClient({
    required this.accessTokenProvider,
    HttpClient? httpClient,
    Uri? baseUri,
  }) : _httpClient = httpClient ?? HttpClient(),
       _baseUri = baseUri ?? MementoGatewayEndpoint.resolve();

  final AccessTokenProvider accessTokenProvider;
  final HttpClient _httpClient;
  final Uri _baseUri;

  @override
  Future<DailyStudySession> createOrGetToday() async {
    final response = await _authenticatedRequest(
      method: 'POST',
      path: '/api/v1/medical-education/study-sessions/today',
    );
    return DailyStudySession.fromJson(_requireDataObject(response.body));
  }

  @override
  Future<StudySessionCardPage> getCards({
    required String sessionId,
    required int afterPosition,
    int limit = 10,
  }) async {
    final response = await _authenticatedRequest(
      method: 'GET',
      path:
          '/api/v1/medical-education/study-sessions/${Uri.encodeComponent(sessionId)}/cards',
      queryParameters: {'afterPosition': '$afterPosition', 'limit': '$limit'},
    );
    return StudySessionCardPage.fromJson(_requireDataObject(response.body));
  }

  @override
  Future<StudyFeedbackBatchReceipt> submitFeedbackBatch(
    StudyFeedbackBatchEnvelope batch,
  ) async {
    final response = await _authenticatedRequest(
      method: 'POST',
      path:
          '/api/v1/medical-education/study-sessions/${Uri.encodeComponent(batch.sessionId)}/feedback-batches',
      body: {
        'batchId': batch.batchId,
        'expectedSessionVersion': batch.expectedSessionVersion,
        'attempts': batch.attempts
            .map(
              (attempt) => {
                'attemptId': attempt.attemptId,
                'itemId': attempt.itemId,
                'presentationNumber': attempt.presentationNumber,
                'feedback': attempt.feedback.apiValue,
                'responseDurationMillis': attempt.responseDurationMillis,
                'hintUsed': attempt.hintUsed,
              },
            )
            .toList(),
      },
      acceptedStatusCodes: const {HttpStatus.accepted},
    );
    return StudyFeedbackBatchReceipt.fromJson(
      _requireDataObject(response.body),
    );
  }

  @override
  Future<StudyFeedbackBatchReceipt> getFeedbackBatch({
    required String sessionId,
    required String batchId,
  }) async {
    final response = await _authenticatedRequest(
      method: 'GET',
      path:
          '/api/v1/medical-education/study-sessions/${Uri.encodeComponent(sessionId)}/feedback-batches/${Uri.encodeComponent(batchId)}',
    );
    return StudyFeedbackBatchReceipt.fromJson(
      _requireDataObject(response.body),
    );
  }

  Future<_StudyGatewayResponse> _authenticatedRequest({
    required String method,
    required String path,
    Map<String, Object?>? body,
    Map<String, String>? queryParameters,
    Set<int> acceptedStatusCodes = const {HttpStatus.ok},
  }) async {
    var accessToken = await _resolveAccessToken();
    var response = await _send(
      method: method,
      path: path,
      accessToken: accessToken,
      body: body,
      queryParameters: queryParameters,
    );
    if (response.statusCode == HttpStatus.unauthorized) {
      accessToken = await _resolveAccessToken(forceRefresh: true);
      response = await _send(
        method: method,
        path: path,
        accessToken: accessToken,
        body: body,
        queryParameters: queryParameters,
      );
    }
    if (response.statusCode == HttpStatus.unauthorized) {
      throw const StudySessionGatewayException(
        'Authentication is required to continue learning.',
        failure: StudySessionGatewayFailure.authenticationRequired,
      );
    }
    if (!acceptedStatusCodes.contains(response.statusCode)) {
      throw StudySessionGatewayException(
        'Study session API failed with HTTP ${response.statusCode}.',
        failure: _failureForStatus(response.statusCode),
        statusCode: response.statusCode,
      );
    }
    return response;
  }

  Future<_StudyGatewayResponse> _send({
    required String method,
    required String path,
    required String accessToken,
    Map<String, Object?>? body,
    Map<String, String>? queryParameters,
  }) async {
    try {
      final request = await _httpClient
          .openUrl(
            method,
            _baseUri.replace(path: path, queryParameters: queryParameters),
          )
          .timeout(const Duration(seconds: 4));
      request.headers.set(HttpHeaders.acceptHeader, 'application/json');
      request.headers.set(HttpHeaders.acceptLanguageHeader, 'zh-CN');
      request.headers.set(
        HttpHeaders.authorizationHeader,
        'Bearer $accessToken',
      );
      if (body != null) {
        request.headers.contentType = ContentType.json;
        request.write(jsonEncode(body));
      }
      final response = await request.close().timeout(
        const Duration(seconds: 6),
      );
      final responseBody = await response.transform(utf8.decoder).join();
      return _StudyGatewayResponse(response.statusCode, responseBody);
    } on StudySessionGatewayException {
      rethrow;
    } catch (error) {
      throw StudySessionGatewayException(
        'Unable to reach the study service.',
        failure: StudySessionGatewayFailure.connectivity,
        cause: error,
      );
    }
  }

  Future<String> _resolveAccessToken({bool forceRefresh = false}) async {
    try {
      final token = await accessTokenProvider(forceRefresh: forceRefresh);
      if (token.trim().isEmpty) {
        throw const StudySessionGatewayException(
          'Authentication is required to continue learning.',
          failure: StudySessionGatewayFailure.authenticationRequired,
        );
      }
      return token.trim();
    } on StudySessionGatewayException {
      rethrow;
    } catch (error) {
      throw StudySessionGatewayException(
        'Authentication is required to continue learning.',
        failure: StudySessionGatewayFailure.authenticationRequired,
        cause: error,
      );
    }
  }

  Map<String, Object?> _requireDataObject(String responseBody) {
    try {
      final decoded = jsonDecode(responseBody);
      if (decoded is Map) {
        final envelope = Map<String, Object?>.from(decoded);
        final data = envelope['data'];
        if (data is Map) {
          return Map<String, Object?>.from(data);
        }
      }
    } catch (_) {
      // Converted into the stable invalid-response error below.
    }
    throw const StudySessionGatewayException(
      'Study session API returned an invalid response.',
      failure: StudySessionGatewayFailure.invalidResponse,
    );
  }

  StudySessionGatewayFailure _failureForStatus(int statusCode) {
    return switch (statusCode) {
      HttpStatus.unauthorized || HttpStatus.forbidden =>
        StudySessionGatewayFailure.authenticationRequired,
      HttpStatus.notFound || HttpStatus.gone =>
        StudySessionGatewayFailure.staleSession,
      HttpStatus.conflict => StudySessionGatewayFailure.conflict,
      >= 500 => StudySessionGatewayFailure.serverUnavailable,
      _ => StudySessionGatewayFailure.invalidResponse,
    };
  }
}

class _StudyGatewayResponse {
  const _StudyGatewayResponse(this.statusCode, this.body);

  final int statusCode;
  final String body;
}
