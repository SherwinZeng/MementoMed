import 'package:memento_med_app/src/features/learning/domain/entities/study_feedback_outbox_snapshot.dart';
import 'package:memento_med_app/src/features/learning/domain/entities/study_session_snapshot.dart';
import 'package:memento_med_app/src/features/learning/domain/study_session_gateway.dart';

/// Deterministic gateway for study-session application and widget tests.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class FakeStudySessionGateway implements StudySessionGateway {
  FakeStudySessionGateway({
    DailyStudySession? session,
    this.failUploads = false,
    this.processedImmediately = true,
    this.createDelay = Duration.zero,
  }) : _session = session ?? sampleStudySession() {
    _allCards = List.unmodifiable(_session.cards);
  }

  final DailyStudySession _session;
  late final List<StudySessionCard> _allCards;
  bool failUploads;
  bool processedImmediately;
  final Duration createDelay;
  final List<StudyFeedbackBatchEnvelope> submittedBatches = [];
  final List<({String sessionId, int afterPosition, int limit})>
  cardPageRequests = [];
  final Map<String, String> _statuses = {};
  final Set<String> staleSessionIds = {};

  @override
  Future<DailyStudySession> createOrGetToday() async {
    if (createDelay > Duration.zero) {
      await Future<void>.delayed(createDelay);
    }
    final firstPage = _allCards.take(10).toList(growable: false);
    final hasMore = _allCards.length > firstPage.length;
    return DailyStudySession(
      sessionId: _session.sessionId,
      sessionVersion: _session.sessionVersion,
      status: _session.status,
      dailyNewWordTarget: _session.dailyNewWordTarget,
      dueReviewCount: _session.dueReviewCount,
      reviewItemCount: _session.reviewItemCount,
      newItemCount: _session.newItemCount,
      completedItemCount: _session.completedItemCount,
      cardPageSize: 10,
      nextCardPosition: hasMore ? firstPage.last.position : null,
      hasMoreCards: hasMore,
      cards: firstPage,
    );
  }

  @override
  Future<StudySessionCardPage> getCards({
    required String sessionId,
    required int afterPosition,
    int limit = 10,
  }) async {
    cardPageRequests.add((
      sessionId: sessionId,
      afterPosition: afterPosition,
      limit: limit,
    ));
    final remaining = _allCards
        .where((card) => card.position > afterPosition)
        .toList(growable: false);
    final cards = remaining.take(limit).toList(growable: false);
    final hasMore = remaining.length > cards.length;
    return StudySessionCardPage(
      sessionId: sessionId,
      pageSize: limit,
      afterPosition: afterPosition,
      nextCardPosition: hasMore && cards.isNotEmpty
          ? cards.last.position
          : null,
      hasMore: hasMore,
      cards: cards,
    );
  }

  @override
  Future<StudyFeedbackBatchReceipt> submitFeedbackBatch(
    StudyFeedbackBatchEnvelope batch,
  ) async {
    submittedBatches.add(batch);
    if (staleSessionIds.contains(batch.sessionId)) {
      throw const StudySessionGatewayException(
        'Study session no longer exists.',
        failure: StudySessionGatewayFailure.staleSession,
        statusCode: 404,
      );
    }
    if (failUploads) {
      throw StateError('simulated network failure');
    }
    final status = processedImmediately ? 'PROCESSED' : 'RECEIVED';
    _statuses[batch.batchId] = status;
    return _receipt(batch, status);
  }

  @override
  Future<StudyFeedbackBatchReceipt> getFeedbackBatch({
    required String sessionId,
    required String batchId,
  }) async {
    final batch = submittedBatches.firstWhere(
      (candidate) => candidate.batchId == batchId,
    );
    final status = _statuses[batchId] ?? 'RECEIVED';
    return _receipt(batch, status);
  }

  void completeBatch(String batchId) {
    _statuses[batchId] = 'PROCESSED';
  }

  StudyFeedbackBatchReceipt _receipt(
    StudyFeedbackBatchEnvelope batch,
    String status,
  ) {
    return StudyFeedbackBatchReceipt(
      batchId: batch.batchId,
      sessionId: batch.sessionId,
      status: status,
      attemptCount: batch.attempts.length,
      acceptedCount: status == 'PROCESSED' ? batch.attempts.length : 0,
      duplicateCount: 0,
      retryCount: 0,
      failureReason: '',
    );
  }
}

DailyStudySession sampleStudySession({int cardCount = 2}) {
  return DailyStudySession(
    sessionId: 'session-today',
    sessionVersion: 1,
    status: 'ACTIVE',
    dailyNewWordTarget: 50,
    dueReviewCount: 1,
    reviewItemCount: 1,
    newItemCount: cardCount > 1 ? cardCount - 1 : 0,
    completedItemCount: 0,
    cardPageSize: 10,
    nextCardPosition: cardCount > 10 ? 9 : null,
    hasMoreCards: cardCount > 10,
    cards: [
      for (var index = 0; index < cardCount; index++)
        StudySessionCard(
          itemId: 'item-$index',
          position: index,
          source: index == 0 ? 'REVIEW' : 'NEW',
          status: 'PENDING',
          contextId: index + 1,
          termId: index + 1,
          departmentDisplayName: '心血管内科',
          departmentEnglishName: 'Cardiology',
          englishTerm: index == 0
              ? 'myocardial infarction'
              : 'cardiac output $index',
          abbreviation: index == 0 ? 'MI' : 'CO',
          pronunciation: index == 0
              ? "/ˌmaɪ.əˌkɑːr.di.əl ɪnˈfɑːrk.ʃən/"
              : '/cardiac-$index/',
          chineseTranslation: index == 0 ? '心肌梗死' : '心输出量 $index',
          chineseDefinition: 'A complete Chinese clinical definition.',
          medicalSystem: '心血管',
          termTypeCode: 'disease',
          termTypeDisplayName: '疾病',
          differentiation: 'Differentiation from confusable terms.',
          termDescription: 'A clinically relevant medical term.',
          clinicalExample: 'Used during bedside assessment.',
          clinicalExampleTranslation: '用于床旁评估。',
          keyPoints: 'Key interpretation value.',
          clinicalTip: 'Clinical safety reminder.',
          sourceReference: 'Test guideline',
          departmentCode: 'cardiology',
          difficultyCode: 'INTERMEDIATE',
          compoundTerm: true,
        ),
    ],
  );
}
