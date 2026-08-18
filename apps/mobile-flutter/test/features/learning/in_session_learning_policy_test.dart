import 'package:flutter_test/flutter_test.dart';
import 'package:memento_med_app/src/features/learning/domain/entities/study_session_snapshot.dart';
import 'package:memento_med_app/src/features/learning/domain/in_session_learning_policy.dart';

/// Domain tests for deterministic in-session vocabulary spacing.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
void main() {
  const policy = InSessionLearningPolicy();

  test('uses wider feedback-specific spacing for a fifty-card pool', () {
    InSessionLearningDecision decision(
      StudyCardFeedback feedback, {
      int step = 0,
      int presentation = 1,
    }) {
      return policy.decide(
        reviewCard: false,
        alreadyLearning: presentation > 1,
        currentLearningStep: step,
        presentationNumber: presentation,
        activePoolSize: 50,
        itemId: 'session:12',
        feedback: feedback,
      );
    }

    expect(
      decision(StudyCardFeedback.again).reinsertAfterCards,
      inInclusiveRange(5, 10),
    );
    expect(
      decision(StudyCardFeedback.hard).reinsertAfterCards,
      inInclusiveRange(12, 20),
    );
    expect(
      decision(StudyCardFeedback.good).reinsertAfterCards,
      inInclusiveRange(25, 35),
    );
    expect(
      decision(
        StudyCardFeedback.good,
        step: 2,
        presentation: 3,
      ).reinsertAfterCards,
      inInclusiveRange(35, 45),
    );
  });

  test('keeps replay stable while varying positions between cards', () {
    int gapFor(String itemId) => policy
        .decide(
          reviewCard: false,
          alreadyLearning: false,
          currentLearningStep: 0,
          presentationNumber: 1,
          activePoolSize: 50,
          itemId: itemId,
          feedback: StudyCardFeedback.good,
        )
        .reinsertAfterCards;

    final firstRun = [
      for (var index = 0; index < 20; index++) gapFor('item-$index'),
    ];
    final replay = [
      for (var index = 0; index < 20; index++) gapFor('item-$index'),
    ];

    expect(replay, firstRun);
    expect(firstRun.toSet().length, greaterThan(5));
  });
}
