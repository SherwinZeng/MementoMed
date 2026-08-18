import 'dart:convert';
import 'dart:io';

import 'package:flutter_test/flutter_test.dart';
import 'package:memento_med_app/src/core/network/memento_gateway_endpoint.dart';
import 'package:memento_med_app/src/features/learning/infrastructure/memory_algorithm_api_client.dart';
import 'package:memento_med_app/src/features/learning/infrastructure/medical_vocabulary_api_client.dart';

/// Flutter behavior tests for the corresponding Memento Med feature.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
void main() {
  test('uses the gateway as the only default backend endpoint', () {
    expect(MementoGatewayEndpoint.resolve().port, 10000);
  });

  test('rejects protected learning requests without an access token', () async {
    final apiClient = MemoryAlgorithmApiClient(
      accessTokenProvider: ({bool forceRefresh = false}) async => '',
    );

    expect(
      apiClient.listSupportedAlgorithms,
      throwsA(isA<MemoryAlgorithmApiException>()),
    );
  });

  test(
    'rejects protected vocabulary requests without an access token',
    () async {
      final apiClient = MedicalVocabularyApiClient(
        accessTokenProvider: ({bool forceRefresh = false}) async => '',
      );

      expect(
        () => apiClient.listDepartmentTerms(
          departmentCode: 'cardiovascular_medicine',
        ),
        throwsA(isA<MedicalVocabularyApiException>()),
      );
    },
  );

  test('loads the backend-owned medical department catalog', () async {
    final server = await HttpServer.bind(InternetAddress.loopbackIPv4, 0);
    addTearDown(server.close);
    final serverOperation = () async {
      final request = await server.first;
      request.response.headers.contentType = ContentType.json;
      request.response.statusCode = HttpStatus.ok;
      request.response.write(
        jsonEncode({
          'data': [
            {
              'code': 'cardiovascular_medicine',
              'displayName': '心血管内科',
              'englishName': 'Cardiology',
              'displayOrder': 1,
            },
          ],
        }),
      );
      await request.response.close();
    }();
    final apiClient = MedicalVocabularyApiClient(
      baseUri: Uri.parse('http://127.0.0.1:${server.port}'),
      accessTokenProvider: ({bool forceRefresh = false}) async => 'token',
    );

    final departments = await apiClient.listDepartments();
    await serverOperation;

    expect(departments.single.code, 'cardiovascular_medicine');
    expect(departments.single.displayName, '心血管内科');
    expect(departments.single.englishName, 'Cardiology');
    expect(departments.single.displayOrder, 1);
  });

  test('refreshes once and retries a gateway request after HTTP 401', () async {
    final server = await HttpServer.bind(InternetAddress.loopbackIPv4, 0);
    addTearDown(server.close);
    final authorizationHeaders = <String>[];
    final serverOperation = () async {
      await for (final request in server) {
        authorizationHeaders.add(
          request.headers.value(HttpHeaders.authorizationHeader) ?? '',
        );
        request.response.headers.contentType = ContentType.json;
        if (authorizationHeaders.length == 1) {
          request.response.statusCode = HttpStatus.unauthorized;
          request.response.write(
            jsonEncode({'code': 'ACCESS_TOKEN_EXPIRED', 'message': 'expired'}),
          );
        } else {
          request.response.statusCode = HttpStatus.ok;
          request.response.write(
            jsonEncode({
              'data': [
                {
                  'code': 'fsrs',
                  'messageKey': 'memory.algorithm.fsrs',
                  'displayName': 'FSRS',
                  'displayOrder': 1,
                },
              ],
            }),
          );
        }
        await request.response.close();
        if (authorizationHeaders.length == 2) {
          break;
        }
      }
    }();
    final forcedRefreshValues = <bool>[];
    final apiClient = MemoryAlgorithmApiClient(
      baseUri: Uri.parse('http://127.0.0.1:${server.port}'),
      accessTokenProvider: ({bool forceRefresh = false}) async {
        forcedRefreshValues.add(forceRefresh);
        return forceRefresh ? 'renewed-token' : 'expired-token';
      },
    );

    final algorithms = await apiClient.listSupportedAlgorithms();
    await serverOperation;

    expect(algorithms.single.code, 'fsrs');
    expect(forcedRefreshValues, [false, true]);
    expect(authorizationHeaders, [
      'Bearer expired-token',
      'Bearer renewed-token',
    ]);
  });

  test(
    'refreshes once and retries a paged vocabulary request after HTTP 401',
    () async {
      final server = await HttpServer.bind(InternetAddress.loopbackIPv4, 0);
      addTearDown(server.close);
      final authorizationHeaders = <String>[];
      final requestUris = <Uri>[];
      final serverOperation = () async {
        await for (final request in server) {
          authorizationHeaders.add(
            request.headers.value(HttpHeaders.authorizationHeader) ?? '',
          );
          requestUris.add(request.uri);
          request.response.headers.contentType = ContentType.json;
          if (authorizationHeaders.length == 1) {
            request.response.statusCode = HttpStatus.unauthorized;
            request.response.write(
              jsonEncode({
                'code': 'ACCESS_TOKEN_EXPIRED',
                'message': 'expired',
              }),
            );
          } else {
            request.response.statusCode = HttpStatus.ok;
            request.response.write(
              jsonEncode({
                'data': {
                  'items': [
                    {
                      'contextId': 1,
                      'termId': 2001,
                      'departmentCode': 'cardiovascular_medicine',
                      'departmentDisplayName': '心血管内科',
                      'departmentEnglishName': 'Cardiology',
                      'englishTerm': 'myocardial infarction',
                      'chineseTranslation': '心肌梗死',
                      'chineseDefinition': '冠状动脉急性闭塞导致心肌坏死。',
                      'pronunciation': '/ˌmaɪ.oʊˈkɑːr.di.əl/',
                      'abbreviation': 'MI',
                      'medicalSystem': '心血管',
                      'termTypeCode': 'disease',
                      'termTypeDisplayName': '疾病',
                      'differentiation': '需与心肌炎鉴别。',
                      'clinicalExample': 'The patient had an acute MI.',
                      'clinicalExampleTranslation': '该患者发生急性心肌梗死。',
                      'keyPoints': '肌钙蛋白超过第 99 百分位。',
                      'clinicalTip': '尽快完成再灌注评估。',
                      'sourceReference': 'ESC/AHA指南',
                      'difficultyDisplayName': '临床',
                      'compoundTerm': true,
                    },
                  ],
                  'pageSize': 100,
                  'nextPageToken': '100',
                  'hasMore': true,
                },
              }),
            );
          }
          await request.response.close();
          if (authorizationHeaders.length == 2) {
            break;
          }
        }
      }();
      final forcedRefreshValues = <bool>[];
      final apiClient = MedicalVocabularyApiClient(
        baseUri: Uri.parse('http://127.0.0.1:${server.port}'),
        accessTokenProvider: ({bool forceRefresh = false}) async {
          forcedRefreshValues.add(forceRefresh);
          return forceRefresh ? 'renewed-token' : 'expired-token';
        },
      );

      final page = await apiClient.listDepartmentTerms(
        departmentCode: 'cardiovascular_medicine',
        pageSize: 100,
        pageToken: '100',
      );
      await serverOperation;

      final term = page.items.single;
      expect(term.contextId, 1);
      expect(term.termId, 2001);
      expect(term.departmentDisplayName, '心血管内科');
      expect(term.departmentEnglishName, 'Cardiology');
      expect(term.englishTerm, 'myocardial infarction');
      expect(term.abbreviation, 'MI');
      expect(term.chineseTranslation, '心肌梗死');
      expect(term.chineseDefinition, '冠状动脉急性闭塞导致心肌坏死。');
      expect(term.medicalSystem, '心血管');
      expect(term.termTypeDisplayName, '疾病');
      expect(term.differentiation, '需与心肌炎鉴别。');
      expect(term.clinicalExample, 'The patient had an acute MI.');
      expect(term.clinicalExampleTranslation, '该患者发生急性心肌梗死。');
      expect(term.keyPoints, '肌钙蛋白超过第 99 百分位。');
      expect(term.clinicalTip, '尽快完成再灌注评估。');
      expect(term.sourceReference, 'ESC/AHA指南');
      expect(term.pronunciation, '/ˌmaɪ.oʊˈkɑːr.di.əl/');
      expect(page.nextPageToken, '100');
      expect(page.hasMore, isTrue);
      expect(forcedRefreshValues, [false, true]);
      expect(authorizationHeaders, [
        'Bearer expired-token',
        'Bearer renewed-token',
      ]);
      expect(
        requestUris.last.queryParameters['departmentCode'],
        'cardiovascular_medicine',
      );
      expect(requestUris.last.queryParameters['pageSize'], '100');
      expect(requestUris.last.queryParameters['pageToken'], '100');
    },
  );
}
