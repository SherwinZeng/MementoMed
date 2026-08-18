import 'dart:convert';
import 'dart:io';

import 'package:flutter_test/flutter_test.dart';
import 'package:memento_med_app/src/features/learning/domain/entities/study_feedback_outbox_snapshot.dart';
import 'package:memento_med_app/src/features/learning/domain/entities/study_session_snapshot.dart';
import 'package:memento_med_app/src/features/learning/infrastructure/learning_plan_api_client.dart';
import 'package:memento_med_app/src/features/learning/infrastructure/study_session_api_client.dart';

/// HTTP contract tests for protected study-plan and session APIs.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
void main() {
  test(
    'loads a real session and durably submits three-level feedback',
    () async {
      final server = await HttpServer.bind(InternetAddress.loopbackIPv4, 0);
      addTearDown(server.close);
      Map<String, Object?>? submittedBody;
      Uri? cardPageUri;
      final serverOperation = () async {
        var requestCount = 0;
        await for (final request in server) {
          requestCount++;
          request.response.headers.contentType = ContentType.json;
          if (request.uri.path.endsWith('/today')) {
            request.response.statusCode = HttpStatus.ok;
            request.response.write(jsonEncode({'data': _sessionJson()}));
          } else if (request.uri.path.endsWith('/cards')) {
            cardPageUri = request.uri;
            request.response.statusCode = HttpStatus.ok;
            request.response.write(jsonEncode({'data': _cardPageJson()}));
          } else {
            submittedBody = Map<String, Object?>.from(
              jsonDecode(await utf8.decoder.bind(request).join()) as Map,
            );
            request.response.statusCode = HttpStatus.accepted;
            request.response.write(
              jsonEncode({
                'data': {
                  'batchId': submittedBody!['batchId'],
                  'sessionId': 'session-today',
                  'status': 'RECEIVED',
                  'attemptCount': 1,
                  'acceptedCount': 0,
                  'duplicateCount': 0,
                  'retryCount': 0,
                  'failureReason': '',
                },
              }),
            );
          }
          await request.response.close();
          if (requestCount == 3) {
            break;
          }
        }
      }();
      final client = StudySessionApiClient(
        baseUri: Uri.parse('http://127.0.0.1:${server.port}'),
        accessTokenProvider: ({bool forceRefresh = false}) async => 'token',
      );

      final session = await client.createOrGetToday();
      final cardPage = await client.getCards(
        sessionId: session.sessionId,
        afterPosition: session.nextCardPosition!,
      );
      final receipt = await client.submitFeedbackBatch(
        StudyFeedbackBatchEnvelope(
          batchId: 'batch-1',
          sessionId: session.sessionId,
          expectedSessionVersion: session.sessionVersion,
          deliveryState: StudyFeedbackDeliveryState.pendingUpload,
          serverStatus: '',
          attempts: [
            StudyFeedbackAttempt(
              attemptId: 'attempt-1',
              sessionId: session.sessionId,
              expectedSessionVersion: session.sessionVersion,
              itemId: session.cards.single.itemId,
              presentationNumber: 1,
              feedback: StudyCardFeedback.hard,
              responseDurationMillis: 1800,
              hintUsed: false,
              answeredAt: DateTime.utc(2026, 8, 17),
            ),
          ],
        ),
      );
      await serverOperation;

      expect(session.cards.single.englishTerm, 'myocardial infarction');
      expect(session.cards.single.chineseTranslation, '心肌梗死');
      expect(session.cards.single.chineseDefinition, '冠状动脉急性闭塞导致心肌坏死。');
      expect(session.cards.single.termTypeDisplayName, '疾病');
      expect(session.cards.single.differentiation, '需与心肌炎鉴别。');
      expect(session.cards.single.clinicalExampleTranslation, '该患者发生急性心肌梗死。');
      expect(session.cards.single.keyPoints, '肌钙蛋白超过第 99 百分位。');
      expect(session.cards.single.clinicalTip, '尽快完成再灌注评估。');
      expect(session.cards.single.sourceReference, 'ESC/AHA指南');
      expect(cardPage.cards.single.itemId, 'item-2');
      expect(cardPageUri?.queryParameters['afterPosition'], '0');
      expect(cardPageUri?.queryParameters['limit'], '10');
      expect(receipt.status, 'RECEIVED');
      expect(submittedBody!['expectedSessionVersion'], 1);
      final attempts = submittedBody!['attempts'] as List;
      expect((attempts.single as Map)['feedback'], 'HARD');
      expect((attempts.single as Map)['presentationNumber'], 1);
    },
  );

  test('creates the backend-owned plan after the first empty lookup', () async {
    final server = await HttpServer.bind(InternetAddress.loopbackIPv4, 0);
    addTearDown(server.close);
    final methods = <String>[];
    Map<String, Object?>? submittedBody;
    final serverOperation = () async {
      await for (final request in server) {
        methods.add(request.method);
        request.response.headers.contentType = ContentType.json;
        request.response.statusCode = HttpStatus.ok;
        if (request.method == 'GET') {
          request.response.write(jsonEncode({'data': null}));
        } else {
          submittedBody = Map<String, Object?>.from(
            jsonDecode(await utf8.decoder.bind(request).join()) as Map,
          );
          request.response.write(
            jsonEncode({
              'data': {
                'dailyNewWordTarget': 50,
                'memoryAlgorithmCode': 'fsrs',
                'departments': submittedBody!['departments'],
              },
            }),
          );
        }
        await request.response.close();
        if (methods.length == 2) {
          break;
        }
      }
    }();
    final client = LearningPlanApiClient(
      baseUri: Uri.parse('http://127.0.0.1:${server.port}'),
      accessTokenProvider: ({bool forceRefresh = false}) async => 'token',
    );

    expect(await client.loadLearningPlan(), isNull);
    final saved = await client.saveLearningPlan(
      dailyNewCards: 50,
      departmentCodes: const [
        'cardiovascular_medicine',
        'obstetrics_and_gynecology',
      ],
    );
    await serverOperation;

    expect(methods, ['GET', 'POST']);
    expect(saved.departmentCodes, contains('obstetrics_and_gynecology'));
    expect(submittedBody!['timeZone'], 'Asia/Shanghai');
    final departments = submittedBody!['departments'] as List;
    expect((departments.first as Map)['primaryDepartment'], isTrue);
  });
}

Map<String, Object?> _sessionJson() {
  return {
    'sessionId': 'session-today',
    'sessionVersion': 1,
    'status': 'ACTIVE',
    'dailyNewWordTarget': 50,
    'dueReviewCount': 1,
    'reviewItemCount': 1,
    'newItemCount': 1,
    'cardPageSize': 10,
    'nextCardPosition': 0,
    'hasMoreCards': true,
    'completedItemCount': 0,
    'cards': [
      {
        'itemId': 'item-1',
        'position': 0,
        'source': 'REVIEW',
        'status': 'PENDING',
        'contextId': 1,
        'termId': 1,
        'departmentDisplayName': '心血管内科',
        'departmentEnglishName': 'Cardiology',
        'englishTerm': 'myocardial infarction',
        'abbreviation': 'MI',
        'pronunciation': '/medical/',
        'chineseTranslation': '心肌梗死',
        'chineseDefinition': '冠状动脉急性闭塞导致心肌坏死。',
        'medicalSystem': '心血管',
        'termTypeCode': 'disease',
        'termTypeDisplayName': '疾病',
        'differentiation': '需与心肌炎鉴别。',
        'clinicalExample': 'Clinical example',
        'clinicalExampleTranslation': '该患者发生急性心肌梗死。',
        'keyPoints': '肌钙蛋白超过第 99 百分位。',
        'clinicalTip': '尽快完成再灌注评估。',
        'sourceReference': 'ESC/AHA指南',
        'departmentCode': 'cardiovascular_medicine',
        'difficultyCode': 'INTERMEDIATE',
        'compoundTerm': true,
      },
    ],
  };
}

Map<String, Object?> _cardPageJson() {
  return {
    'sessionId': 'session-today',
    'pageSize': 10,
    'afterPosition': 0,
    'nextCardPosition': null,
    'hasMore': false,
    'cards': [
      {
        'itemId': 'item-2',
        'position': 1,
        'source': 'NEW',
        'status': 'PENDING',
        'contextId': 2,
        'termId': 2,
        'departmentDisplayName': '心血管内科',
        'departmentEnglishName': 'Cardiology',
        'englishTerm': 'cardiac output',
        'abbreviation': 'CO',
        'pronunciation': '/cardiac/',
        'chineseTranslation': '心输出量',
        'chineseDefinition': '每分钟由心室泵出的血液总量。',
        'medicalSystem': '心血管',
        'termTypeCode': 'laboratory_test',
        'termTypeDisplayName': '检验指标',
        'differentiation': '需结合心率与每搏量判断。',
        'clinicalExample': 'Clinical example',
        'clinicalExampleTranslation': '应结合心率与每搏量评估心输出量。',
        'keyPoints': 'CO = HR × SV',
        'clinicalTip': '注意体表面积校正。',
        'sourceReference': '临床教材',
        'departmentCode': 'cardiovascular_medicine',
        'difficultyCode': 'INTERMEDIATE',
        'compoundTerm': true,
      },
    ],
  };
}
