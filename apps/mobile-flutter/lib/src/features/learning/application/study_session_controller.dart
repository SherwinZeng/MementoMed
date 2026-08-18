import 'dart:async';
import 'dart:math';

import 'package:flutter/foundation.dart';

import '../domain/entities/study_feedback_outbox_snapshot.dart';
import '../domain/entities/study_session_snapshot.dart';
import '../domain/in_session_learning_policy.dart';
import '../domain/study_feedback_outbox.dart';
import '../domain/study_session_gateway.dart';

/// Loading phase exposed to the study-session presentation.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
enum StudySessionLoadState { initial, loading, ready, complete, failed }

/// Learner-facing synchronization state for locally durable feedback.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
enum StudyFeedbackSyncState {
  synced,
  queued,
  syncing,
  processing,
  offline,
  attention,
}

/// Coordinates a daily session without coupling widgets to HTTP or storage.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class StudySessionController extends ChangeNotifier {
  StudySessionController({
    required this.gateway,
    required this.outbox,
    this.batchSize = 10,
    this.batchLimit = 50,
    this.flushDelay = const Duration(seconds: 8),
    this.processingPollDelay = const Duration(seconds: 2),
  });

  final StudySessionGateway gateway;
  final StudyFeedbackOutbox outbox;
  final int batchSize;
  final int batchLimit;
  final Duration flushDelay;
  final Duration processingPollDelay;
  final Random _random = Random();

  StudySessionLoadState _loadState = StudySessionLoadState.initial;
  StudyFeedbackSyncState _syncState = StudyFeedbackSyncState.synced;
  DailyStudySession? _session;
  StudyFeedbackOutboxSnapshot _outboxSnapshot =
      const StudyFeedbackOutboxSnapshot.empty();
  final List<StudySessionCard> _loadedCards = [];
  final List<StudySessionCard> _firstPresentationQueue = [];
  final List<_ScheduledRepetition> _scheduledRepetitions = [];
  final Set<String> _locallyGraduatedItemIds = {};
  final Map<String, _LocalLearningState> _learningStates = {};
  final InSessionLearningPolicy _learningPolicy =
      const InSessionLearningPolicy();
  StudySessionCard? _currentCard;
  int _currentPresentationNumber = 0;
  bool _currentFromFirstPresentationQueue = false;
  int _answerOrdinal = 0;
  int? _nextCardPosition;
  DateTime _cardPresentedAt = DateTime.now();
  StudyCardFeedback? _lastFeedback;
  Object? _loadError;
  bool _savingAnswer = false;
  bool _synchronizing = false;
  bool _prefetchingCards = false;
  bool _hasMoreCards = false;
  bool _forceSyncRequested = false;
  bool _disposed = false;
  Timer? _syncTimer;

  StudySessionLoadState get loadState => _loadState;
  StudyFeedbackSyncState get syncState => _syncState;
  DailyStudySession? get session => _session;
  StudyCardFeedback? get lastFeedback => _lastFeedback;
  Object? get loadError => _loadError;
  bool get savingAnswer => _savingAnswer;
  bool get prefetchingCards => _prefetchingCards;
  int get loadedCardCount => _loadedCards.length;

  StudySessionCard? get currentCard => _currentCard;

  int get currentPresentationNumber => _currentPresentationNumber;

  int get currentLearningStep {
    final card = currentCard;
    return card == null ? 0 : _learningStates[card.itemId]?.learningStep ?? 0;
  }

  int get currentRequiredLearningSteps {
    final card = currentCard;
    if (card == null) {
      return 0;
    }
    final state = _learningStates[card.itemId];
    if (card.reviewCard && state != null && !state.relearning) {
      return 1;
    }
    return card.reviewCard
        ? InSessionLearningPolicy.reviewRelearningRequiredSteps
        : InSessionLearningPolicy.newCardRequiredSteps;
  }

  String get currentPresentationKey {
    final card = currentCard;
    return card == null ? '' : '${card.itemId}:$_currentPresentationNumber';
  }

  int get totalCardCount => _session?.totalItemCount ?? 0;

  int get answeredCount {
    final session = _session;
    if (session == null) {
      return 0;
    }
    return min(
      totalCardCount,
      session.completedItemCount + _locallyGraduatedItemIds.length,
    );
  }

  int get queuedAnswerCount {
    return _outboxSnapshot.pendingAttempts.length +
        _outboxSnapshot.batches.fold<int>(
          0,
          (count, batch) => count + batch.attempts.length,
        );
  }

  Future<void> initialize() async {
    _loadState = StudySessionLoadState.loading;
    _loadError = null;
    _notify();
    try {
      _outboxSnapshot = await outbox.read();
      _session = await gateway.createOrGetToday();
      final sessionId = _session!.sessionId;
      _loadedCards.clear();
      _firstPresentationQueue.clear();
      _scheduledRepetitions.clear();
      _locallyGraduatedItemIds.clear();
      _learningStates.clear();
      _currentCard = null;
      _currentPresentationNumber = 0;
      _currentFromFirstPresentationQueue = false;
      _answerOrdinal = 0;
      _nextCardPosition = _session!.nextCardPosition;
      _hasMoreCards = _session!.hasMoreCards;
      _appendCards(_session!.cards, sessionId: sessionId);
      _selectNextCard();
      while (currentCard == null && _hasMoreCards) {
        await _loadNextCardPage();
      }
      _refreshLoadState();
      _cardPresentedAt = DateTime.now();
      _notify();
      _prefetchWhenBufferLow();
      unawaited(synchronize(forceStage: true));
    } catch (error) {
      _loadError = error;
      _loadState = StudySessionLoadState.failed;
      _notify();
    }
  }

  Future<void> answer(StudyCardFeedback feedback) async {
    final session = _session;
    final card = currentCard;
    if (session == null || card == null || _savingAnswer) {
      return;
    }

    _savingAnswer = true;
    _notify();
    final answeredAt = DateTime.now().toUtc();
    final elapsed = answeredAt.difference(_cardPresentedAt.toUtc());
    final responseDuration = elapsed.inMilliseconds.clamp(0, 3600000);
    final attempt = StudyFeedbackAttempt(
      attemptId: _newIdentifier('attempt'),
      sessionId: session.sessionId,
      expectedSessionVersion: session.sessionVersion,
      itemId: card.itemId,
      presentationNumber: _currentPresentationNumber,
      feedback: feedback,
      responseDurationMillis: responseDuration,
      hintUsed: false,
      answeredAt: answeredAt,
    );

    try {
      await outbox.append(attempt);
      _outboxSnapshot = await outbox.read();
      _applyAcceptedLocalAttempt(card, attempt);
      _lastFeedback = feedback;
      _currentCard = null;
      _currentPresentationNumber = 0;
      _currentFromFirstPresentationQueue = false;
      _selectNextCard();
      _refreshLoadState();
      _cardPresentedAt = DateTime.now();
      _savingAnswer = false;
      _syncState = StudyFeedbackSyncState.queued;
      _notify();
      _prefetchWhenBufferLow();

      if (_loadState == StudySessionLoadState.complete ||
          _pendingAttemptCount(session.sessionId) >= batchSize) {
        unawaited(
          synchronize(forceStage: _loadState == StudySessionLoadState.complete),
        );
      } else {
        _scheduleSynchronization(flushDelay, forceStage: true);
      }
    } catch (error) {
      _savingAnswer = false;
      _loadError = error;
      _syncState = StudyFeedbackSyncState.attention;
      _notify();
    }
  }

  Future<void> synchronize({bool forceStage = false}) async {
    final session = _session;
    if (session == null) {
      return;
    }
    if (_synchronizing) {
      _forceSyncRequested = _forceSyncRequested || forceStage;
      return;
    }

    _synchronizing = true;
    _syncTimer?.cancel();
    _syncState = StudyFeedbackSyncState.syncing;
    _notify();
    var networkFailed = false;
    try {
      await _stageEligibleBatches(session, forceStage: forceStage);
      _outboxSnapshot = await outbox.read();
      final batches = _outboxSnapshot.batches.toList(growable: false);

      for (final batch in batches) {
        if (batch.deliveryState == StudyFeedbackDeliveryState.deadLetter) {
          continue;
        }
        try {
          StudyFeedbackBatchReceipt receipt;
          if (batch.deliveryState == StudyFeedbackDeliveryState.pendingUpload) {
            receipt = await gateway.submitFeedbackBatch(batch);
            await outbox.markAccepted(batch.batchId, receipt.status);
          } else {
            receipt = await gateway.getFeedbackBatch(
              sessionId: batch.sessionId,
              batchId: batch.batchId,
            );
          }
          if (receipt.processed) {
            await outbox.removeBatch(batch.batchId);
          } else {
            await outbox.updateServerStatus(batch.batchId, receipt.status);
          }
        } catch (error) {
          if (error is StudySessionGatewayException &&
              error.failure == StudySessionGatewayFailure.staleSession) {
            await outbox.removeBatch(batch.batchId);
            continue;
          }
          if (error is StudySessionGatewayException &&
              _requiresLearnerAttention(error.failure)) {
            await outbox.markAccepted(batch.batchId, 'DEAD_LETTER');
            continue;
          }
          networkFailed = true;
          break;
        }
      }
    } finally {
      _outboxSnapshot = await outbox.read();
      _synchronizing = false;
      _refreshSyncState(networkFailed: networkFailed);
      _notify();

      final rerun = _forceSyncRequested;
      _forceSyncRequested = false;
      if (!_disposed && rerun) {
        unawaited(synchronize(forceStage: true));
      } else if (!_disposed && _hasAcceptedBatch()) {
        _scheduleSynchronization(processingPollDelay);
      } else if (!_disposed && networkFailed) {
        _scheduleSynchronization(flushDelay, forceStage: true);
      }
    }
  }

  Future<void> retry() async {
    if (_loadState == StudySessionLoadState.failed) {
      if (_session != null && _hasMoreCards) {
        _loadState = StudySessionLoadState.loading;
        _loadError = null;
        _notify();
        await _recoverCardBuffer();
        return;
      }
      await initialize();
      return;
    }
    await synchronize(forceStage: true);
  }

  void _refreshLoadState() {
    if (currentCard != null) {
      _loadState = StudySessionLoadState.ready;
    } else if (_hasMoreCards) {
      _loadState = StudySessionLoadState.loading;
    } else {
      _loadState = StudySessionLoadState.complete;
    }
  }

  int get _remainingBufferedCards {
    return _firstPresentationQueue.length +
        (_currentFromFirstPresentationQueue ? 1 : 0);
  }

  void _prefetchWhenBufferLow() {
    if (!_disposed &&
        _hasMoreCards &&
        !_prefetchingCards &&
        (currentCard == null || _remainingBufferedCards <= 3)) {
      unawaited(_prefetchCards());
    }
  }

  Future<void> _prefetchCards() async {
    final wasWaitingForCard = currentCard == null;
    try {
      await _loadNextCardPage();
      _selectNextCard();
      _refreshLoadState();
      if (wasWaitingForCard && currentCard != null) {
        _cardPresentedAt = DateTime.now();
      }
      _notify();
      _prefetchWhenBufferLow();
    } catch (error) {
      _loadError = error;
      if (currentCard == null) {
        _loadState = StudySessionLoadState.failed;
      }
      _notify();
    }
  }

  Future<void> _recoverCardBuffer() async {
    try {
      while (currentCard == null && _hasMoreCards) {
        await _loadNextCardPage();
      }
      _selectNextCard();
      _refreshLoadState();
      _cardPresentedAt = DateTime.now();
      _notify();
      _prefetchWhenBufferLow();
    } catch (error) {
      _loadError = error;
      _loadState = StudySessionLoadState.failed;
      _notify();
    }
  }

  Future<void> _loadNextCardPage() async {
    final session = _session;
    final afterPosition = _nextCardPosition;
    if (session == null || !_hasMoreCards || afterPosition == null) {
      return;
    }
    if (_prefetchingCards) {
      return;
    }

    _prefetchingCards = true;
    try {
      final page = await gateway.getCards(
        sessionId: session.sessionId,
        afterPosition: afterPosition,
        limit: session.cardPageSize > 0 ? session.cardPageSize : 10,
      );
      if (page.sessionId != session.sessionId) {
        throw StateError('Study card page belongs to another session.');
      }
      if (page.afterPosition != afterPosition) {
        throw StateError('Study card page returned a mismatched cursor.');
      }
      if (page.hasMore && page.nextCardPosition == null) {
        throw StateError('Study card page omitted its continuation cursor.');
      }
      if (page.hasMore &&
          (page.cards.isEmpty || page.nextCardPosition! <= afterPosition)) {
        throw StateError('Study card page did not advance its cursor.');
      }
      if (page.cards.any((card) => card.position <= afterPosition)) {
        throw StateError('Study card page contains an invalid position.');
      }
      _appendCards(page.cards, sessionId: session.sessionId);
      _nextCardPosition = page.nextCardPosition;
      _hasMoreCards = page.hasMore;
      _selectNextCard();
    } finally {
      _prefetchingCards = false;
    }
  }

  void _appendCards(
    Iterable<StudySessionCard> cards, {
    required String sessionId,
  }) {
    final loadedItemIds = _loadedCards.map((card) => card.itemId).toSet();
    final attemptsByItem = <String, List<StudyFeedbackAttempt>>{};
    for (final attempt in _outboxSnapshot.attemptsForSession(sessionId)) {
      attemptsByItem.putIfAbsent(attempt.itemId, () => []).add(attempt);
    }
    for (final attempts in attemptsByItem.values) {
      attempts.sort((left, right) {
        final byPresentation = left.presentationNumber.compareTo(
          right.presentationNumber,
        );
        return byPresentation != 0
            ? byPresentation
            : left.answeredAt.compareTo(right.answeredAt);
      });
    }

    for (final card in cards) {
      if (!loadedItemIds.add(card.itemId)) {
        continue;
      }
      _loadedCards.add(card);
      final state = _LocalLearningState(
        presentationCount: card.presentationCount,
        learningStep: card.learningStep,
        relearning: card.status == 'LEARNING',
      );
      InSessionLearningDecision? latestDecision;
      for (final attempt in attemptsByItem[card.itemId] ?? const []) {
        if (attempt.presentationNumber <= state.presentationCount) {
          continue;
        }
        if (attempt.presentationNumber != state.presentationCount + 1) {
          break;
        }
        latestDecision = _learningPolicy.decide(
          reviewCard: card.reviewCard,
          alreadyLearning: state.relearning,
          currentLearningStep: state.learningStep,
          presentationNumber: attempt.presentationNumber,
          activePoolSize: _activePoolSize,
          itemId: card.itemId,
          feedback: attempt.feedback,
        );
        state
          ..presentationCount = attempt.presentationNumber
          ..learningStep = latestDecision.learningStep
          ..relearning = !latestDecision.graduated;
        if (latestDecision.graduated) {
          _locallyGraduatedItemIds.add(card.itemId);
          break;
        }
      }
      _learningStates[card.itemId] = state;
      if (card.completed || _locallyGraduatedItemIds.contains(card.itemId)) {
        continue;
      }
      if (state.presentationCount > 0) {
        _scheduledRepetitions.add(
          _ScheduledRepetition(
            card: card,
            dueAfterAnswerOrdinal:
                _answerOrdinal + (latestDecision?.reinsertAfterCards ?? 0),
          ),
        );
      } else {
        _firstPresentationQueue.add(card);
      }
    }
  }

  void _applyAcceptedLocalAttempt(
    StudySessionCard card,
    StudyFeedbackAttempt attempt,
  ) {
    final state = _learningStates[card.itemId];
    if (state == null ||
        attempt.presentationNumber != state.presentationCount + 1) {
      throw StateError('Local study presentation is out of order.');
    }
    final decision = _learningPolicy.decide(
      reviewCard: card.reviewCard,
      alreadyLearning: state.relearning,
      currentLearningStep: state.learningStep,
      presentationNumber: attempt.presentationNumber,
      activePoolSize: _activePoolSize,
      itemId: card.itemId,
      feedback: attempt.feedback,
    );
    state
      ..presentationCount = attempt.presentationNumber
      ..learningStep = decision.learningStep
      ..relearning = !decision.graduated;
    _answerOrdinal++;
    if (decision.graduated) {
      _locallyGraduatedItemIds.add(card.itemId);
      return;
    }
    _scheduledRepetitions.add(
      _ScheduledRepetition(
        card: card,
        dueAfterAnswerOrdinal: _answerOrdinal + decision.reinsertAfterCards,
      ),
    );
  }

  void _selectNextCard() {
    if (_currentCard != null) {
      return;
    }
    _scheduledRepetitions.removeWhere(
      (entry) =>
          entry.card.completed ||
          _locallyGraduatedItemIds.contains(entry.card.itemId),
    );
    _firstPresentationQueue.removeWhere(
      (card) =>
          card.completed || _locallyGraduatedItemIds.contains(card.itemId),
    );
    _scheduledRepetitions.sort((left, right) {
      final byDue = left.dueAfterAnswerOrdinal.compareTo(
        right.dueAfterAnswerOrdinal,
      );
      return byDue != 0 ? byDue : left.card.itemId.compareTo(right.card.itemId);
    });

    StudySessionCard? selected;
    final dueIndex = _scheduledRepetitions.indexWhere(
      (entry) => entry.dueAfterAnswerOrdinal <= _answerOrdinal,
    );
    if (dueIndex >= 0) {
      selected = _scheduledRepetitions.removeAt(dueIndex).card;
      _currentFromFirstPresentationQueue = false;
    } else if (_firstPresentationQueue.isNotEmpty) {
      selected = _firstPresentationQueue.removeAt(0);
      _currentFromFirstPresentationQueue = true;
    } else if (!_hasMoreCards && _scheduledRepetitions.isNotEmpty) {
      selected = _scheduledRepetitions.removeAt(0).card;
      _currentFromFirstPresentationQueue = false;
    }

    _currentCard = selected;
    _currentPresentationNumber = selected == null
        ? 0
        : (_learningStates[selected.itemId]?.presentationCount ?? 0) + 1;
  }

  int get _activePoolSize => max(1, totalCardCount);

  Future<void> _stageEligibleBatches(
    DailyStudySession session, {
    required bool forceStage,
  }) async {
    while (true) {
      _outboxSnapshot = await outbox.read();
      StudyFeedbackAttempt? eligible;
      for (final attempt in _outboxSnapshot.pendingAttempts) {
        final canStage =
            forceStage ||
            (attempt.sessionId == session.sessionId &&
                _pendingAttemptCount(attempt.sessionId) >= batchSize);
        if (canStage) {
          eligible = attempt;
          break;
        }
      }
      if (eligible == null) {
        return;
      }
      final staged = await outbox.stageBatch(
        batchId: _newIdentifier('batch'),
        sessionId: eligible.sessionId,
        expectedSessionVersion: eligible.expectedSessionVersion,
        maxAttempts: batchLimit,
      );
      if (staged == null) {
        return;
      }
    }
  }

  int _pendingAttemptCount(String sessionId) {
    return _outboxSnapshot.pendingAttempts
        .where((attempt) => attempt.sessionId == sessionId)
        .length;
  }

  bool _hasAcceptedBatch() {
    return _outboxSnapshot.batches.any(
      (batch) => batch.deliveryState == StudyFeedbackDeliveryState.accepted,
    );
  }

  bool _requiresLearnerAttention(StudySessionGatewayFailure failure) {
    return failure == StudySessionGatewayFailure.authenticationRequired ||
        failure == StudySessionGatewayFailure.conflict ||
        failure == StudySessionGatewayFailure.invalidResponse;
  }

  void _refreshSyncState({required bool networkFailed}) {
    final sessionId = _session?.sessionId;
    if (sessionId == null) {
      _syncState = StudyFeedbackSyncState.synced;
      return;
    }
    final batches = _outboxSnapshot.batches;
    if (batches.any(
      (batch) => batch.deliveryState == StudyFeedbackDeliveryState.deadLetter,
    )) {
      _syncState = StudyFeedbackSyncState.attention;
    } else if (networkFailed) {
      _syncState = StudyFeedbackSyncState.offline;
    } else if (batches.any(
      (batch) => batch.deliveryState == StudyFeedbackDeliveryState.accepted,
    )) {
      _syncState = StudyFeedbackSyncState.processing;
    } else if (batches.isNotEmpty ||
        _outboxSnapshot.pendingAttempts.isNotEmpty) {
      _syncState = StudyFeedbackSyncState.queued;
    } else {
      _syncState = StudyFeedbackSyncState.synced;
    }
  }

  void _scheduleSynchronization(Duration delay, {bool forceStage = false}) {
    if (_disposed) {
      return;
    }
    _syncTimer?.cancel();
    _syncTimer = Timer(
      delay,
      () => unawaited(synchronize(forceStage: forceStage)),
    );
  }

  String _newIdentifier(String prefix) {
    final timestamp = DateTime.now().microsecondsSinceEpoch.toRadixString(36);
    final entropy = _random.nextInt(0x7fffffff).toRadixString(36);
    return '${prefix}_${timestamp}_$entropy';
  }

  void _notify() {
    if (!_disposed) {
      notifyListeners();
    }
  }

  @override
  void dispose() {
    _disposed = true;
    _syncTimer?.cancel();
    super.dispose();
  }
}

class _LocalLearningState {
  _LocalLearningState({
    required this.presentationCount,
    required this.learningStep,
    required this.relearning,
  });

  int presentationCount;
  int learningStep;
  bool relearning;
}

class _ScheduledRepetition {
  const _ScheduledRepetition({
    required this.card,
    required this.dueAfterAnswerOrdinal,
  });

  final StudySessionCard card;
  final int dueAfterAnswerOrdinal;
}
