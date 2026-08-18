import 'package:flutter_test/flutter_test.dart';
import 'package:memento_med_app/src/features/learning/application/study_session_controller.dart';
import 'package:memento_med_app/src/features/learning/domain/entities/study_feedback_outbox_snapshot.dart';
import 'package:memento_med_app/src/features/learning/domain/entities/study_session_snapshot.dart';

import '../../support/fake_study_session_gateway.dart';
import '../../support/memory_study_feedback_outbox.dart';

/// Reliability tests for client-side study feedback coordination.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
void main() {
  test('persists an answer before moving to the next card', () async {
    final gateway = FakeStudySessionGateway(
      session: sampleStudySession(cardCount: 2),
    );
    final outbox = MemoryStudyFeedbackOutbox();
    final controller = StudySessionController(
      gateway: gateway,
      outbox: outbox,
      flushDelay: const Duration(days: 1),
    );

    await controller.initialize();
    expect(controller.currentCard?.itemId, 'item-0');

    await controller.answer(StudyCardFeedback.good);

    expect(controller.currentCard?.itemId, 'item-1');
    expect(controller.answeredCount, 1);
    final snapshot = await outbox.read();
    expect(snapshot.pendingAttempts, hasLength(1));
    expect(snapshot.pendingAttempts.single.feedback, StudyCardFeedback.good);
    expect(gateway.submittedBatches, isEmpty);
    controller.dispose();
  });

  test(
    'retries the same durable batch without asking for another answer',
    () async {
      final gateway = FakeStudySessionGateway(
        session: sampleStudySession(cardCount: 1),
        failUploads: true,
      );
      final outbox = MemoryStudyFeedbackOutbox();
      final controller = StudySessionController(
        gateway: gateway,
        outbox: outbox,
        flushDelay: const Duration(days: 1),
      );

      await controller.initialize();
      await controller.answer(StudyCardFeedback.again);
      await controller.synchronize(forceStage: true);
      await Future<void>.delayed(const Duration(milliseconds: 10));

      final failedSnapshot = await outbox.read();
      expect(controller.loadState, StudySessionLoadState.ready);
      expect(controller.currentCard?.itemId, 'item-0');
      expect(controller.answeredCount, 0);
      expect(failedSnapshot.batches, hasLength(1));
      final originalBatchId = failedSnapshot.batches.single.batchId;

      gateway.failUploads = false;
      await controller.synchronize(forceStage: true);

      expect(gateway.submittedBatches, hasLength(2));
      expect(
        gateway.submittedBatches.map((batch) => batch.batchId),
        everyElement(originalBatchId),
      );
      expect((await outbox.read()).batches, isEmpty);
      expect(controller.answeredCount, 0);
      controller.dispose();
    },
  );

  test('drains feedback left by an earlier daily session', () async {
    final gateway = FakeStudySessionGateway();
    final outbox = MemoryStudyFeedbackOutbox();
    await outbox.append(
      StudyFeedbackAttempt(
        attemptId: 'attempt-yesterday',
        sessionId: 'session-yesterday',
        expectedSessionVersion: 4,
        itemId: 'item-yesterday',
        feedback: StudyCardFeedback.hard,
        responseDurationMillis: 2200,
        hintUsed: false,
        answeredAt: DateTime.utc(2026, 8, 16),
      ),
    );
    final controller = StudySessionController(
      gateway: gateway,
      outbox: outbox,
      flushDelay: const Duration(days: 1),
    );

    await controller.initialize();
    await Future<void>.delayed(const Duration(milliseconds: 10));

    expect(gateway.submittedBatches, hasLength(1));
    expect(gateway.submittedBatches.single.sessionId, 'session-yesterday');
    expect(gateway.submittedBatches.single.expectedSessionVersion, 4);
    expect((await outbox.read()).batches, isEmpty);
    controller.dispose();
  });

  test(
    'drops a stale session batch and continues syncing the current session',
    () async {
      final gateway = FakeStudySessionGateway();
      gateway.staleSessionIds.add('session-removed-by-server');
      final outbox = MemoryStudyFeedbackOutbox();
      await outbox.append(
        StudyFeedbackAttempt(
          attemptId: 'attempt-stale',
          sessionId: 'session-removed-by-server',
          expectedSessionVersion: 1,
          itemId: 'item-stale',
          feedback: StudyCardFeedback.hard,
          responseDurationMillis: 1200,
          hintUsed: false,
          answeredAt: DateTime.utc(2026, 8, 16),
        ),
      );
      await outbox.append(
        StudyFeedbackAttempt(
          attemptId: 'attempt-current',
          sessionId: 'session-today',
          expectedSessionVersion: 1,
          itemId: 'item-0',
          feedback: StudyCardFeedback.good,
          responseDurationMillis: 900,
          hintUsed: false,
          answeredAt: DateTime.utc(2026, 8, 17),
        ),
      );
      final controller = StudySessionController(
        gateway: gateway,
        outbox: outbox,
        flushDelay: const Duration(days: 1),
      );

      await controller.initialize();
      await Future<void>.delayed(const Duration(milliseconds: 10));

      expect(
        gateway.submittedBatches.map((batch) => batch.sessionId),
        orderedEquals(const ['session-removed-by-server', 'session-today']),
      );
      expect((await outbox.read()).batches, isEmpty);
      expect(controller.syncState, StudyFeedbackSyncState.synced);
      controller.dispose();
    },
  );

  test(
    'prefetches the next ten cards when three buffered cards remain',
    () async {
      final gateway = FakeStudySessionGateway(
        session: sampleStudySession(cardCount: 25),
      );
      final controller = StudySessionController(
        gateway: gateway,
        outbox: MemoryStudyFeedbackOutbox(),
        flushDelay: const Duration(days: 1),
      );

      await controller.initialize();
      expect(controller.loadedCardCount, 10);
      expect(controller.totalCardCount, 25);

      for (var index = 0; index < 7; index++) {
        await controller.answer(StudyCardFeedback.good);
      }
      await Future<void>.delayed(Duration.zero);

      expect(gateway.cardPageRequests, hasLength(1));
      expect(gateway.cardPageRequests.single.afterPosition, 9);
      expect(gateway.cardPageRequests.single.limit, 10);
      expect(controller.loadedCardCount, 20);

      for (var index = 7; index < 10; index++) {
        await controller.answer(StudyCardFeedback.good);
      }
      expect(controller.currentCard?.itemId, 'item-10');
      expect(controller.loadState, StudySessionLoadState.ready);
      controller.dispose();
    },
  );

  test(
    'requires four spaced good answers before a new card graduates',
    () async {
      final session = DailyStudySession(
        sessionId: 'new-card-session',
        sessionVersion: 1,
        status: 'ACTIVE',
        dailyNewWordTarget: 50,
        dueReviewCount: 0,
        reviewItemCount: 0,
        newItemCount: 1,
        completedItemCount: 0,
        cards: const [
          StudySessionCard(
            itemId: 'new-card',
            position: 0,
            source: 'NEW',
            status: 'PENDING',
            termId: 99,
            englishTerm: 'afterload',
            pronunciation: '/afterload/',
            chineseDefinition: '后负荷',
            termDescription: '',
            clinicalExample: '',
            departmentCode: 'cardiology',
            difficultyCode: 'INTERMEDIATE',
            compoundTerm: false,
          ),
        ],
      );
      final outbox = MemoryStudyFeedbackOutbox();
      final gateway = FakeStudySessionGateway(
        session: session,
        failUploads: true,
      );
      final controller = StudySessionController(
        gateway: gateway,
        outbox: outbox,
        flushDelay: const Duration(days: 1),
      );

      await controller.initialize();
      for (var step = 1; step <= 3; step++) {
        await controller.answer(StudyCardFeedback.good);
        expect(controller.loadState, StudySessionLoadState.ready);
        expect(controller.currentCard?.itemId, 'new-card');
        expect(controller.currentLearningStep, step);
        expect(controller.answeredCount, 0);
      }
      await controller.answer(StudyCardFeedback.good);

      expect(controller.loadState, StudySessionLoadState.complete);
      expect(controller.answeredCount, 1);
      final attempts = (await outbox.read()).attemptsForSession(
        session.sessionId,
      );
      expect(
        attempts.map((attempt) => attempt.presentationNumber),
        orderedEquals(const [1, 2, 3, 4]),
      );
      controller.dispose();
    },
  );
}
