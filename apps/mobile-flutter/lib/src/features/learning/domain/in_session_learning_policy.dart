import 'entities/study_session_snapshot.dart';

/// Controls deterministic learning steps and spacing inside one study session.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class InSessionLearningPolicy {
  const InSessionLearningPolicy();

  static const int newCardRequiredSteps = 4;
  static const int reviewRelearningRequiredSteps = 2;

  InSessionLearningDecision decide({
    required bool reviewCard,
    required bool alreadyLearning,
    required int currentLearningStep,
    required int presentationNumber,
    required int activePoolSize,
    required String itemId,
    required StudyCardFeedback feedback,
  }) {
    final firstReview =
        reviewCard && !alreadyLearning && presentationNumber == 1;
    if (firstReview && feedback == StudyCardFeedback.good) {
      return const InSessionLearningDecision(
        learningStep: 0,
        graduated: true,
        reinsertAfterCards: 0,
        requiredLearningSteps: 1,
      );
    }

    final nextStep = switch (feedback) {
      StudyCardFeedback.good => currentLearningStep + 1,
      StudyCardFeedback.hard => currentLearningStep,
      StudyCardFeedback.again => 0,
    };
    final requiredSteps = reviewCard
        ? reviewRelearningRequiredSteps
        : newCardRequiredSteps;
    final graduated = nextStep >= requiredSteps;
    return InSessionLearningDecision(
      learningStep: nextStep,
      graduated: graduated,
      reinsertAfterCards: graduated
          ? 0
          : _deterministicGap(
              itemId: itemId,
              presentationNumber: presentationNumber,
              learningStep: nextStep,
              activePoolSize: activePoolSize,
              feedback: feedback,
            ),
      requiredLearningSteps: requiredSteps,
    );
  }

  int _deterministicGap({
    required String itemId,
    required int presentationNumber,
    required int learningStep,
    required int activePoolSize,
    required StudyCardFeedback feedback,
  }) {
    late final int lowerBound;
    late final int upperBound;
    switch (feedback) {
      case StudyCardFeedback.again:
        lowerBound = _max(5, (activePoolSize * 0.10).round());
        upperBound = _max(lowerBound, (activePoolSize * 0.20).round());
      case StudyCardFeedback.hard:
        lowerBound = _max(10, (activePoolSize * 0.24).round());
        upperBound = _max(lowerBound, (activePoolSize * 0.40).round());
      case StudyCardFeedback.good:
        final lowerRatio = _minDouble(0.70, 0.40 + learningStep * 0.10);
        final upperRatio = _minDouble(1, lowerRatio + 0.20);
        lowerBound = _max(20, (activePoolSize * lowerRatio).round());
        upperBound = _max(lowerBound, (activePoolSize * upperRatio).round());
    }
    final hash = _stableHash(itemId, presentationNumber, learningStep);
    return lowerBound + hash % (upperBound - lowerBound + 1);
  }

  int _stableHash(String itemId, int presentationNumber, int learningStep) {
    var hash = 0x811c9dc5;
    for (final codeUnit in itemId.codeUnits) {
      hash = ((hash ^ codeUnit) * 0x01000193) & 0xffffffff;
    }
    hash = (hash ^ (presentationNumber * 0x45d9f3b)) & 0xffffffff;
    hash = (hash ^ (learningStep * 0x119de1f3)) & 0xffffffff;
    if ((hash & 0x80000000) != 0) {
      hash -= 0x100000000;
    }
    return hash;
  }

  int _max(int left, int right) => left > right ? left : right;

  double _minDouble(double left, double right) => left < right ? left : right;
}

/// Result of one local or server-side in-session learning transition.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class InSessionLearningDecision {
  const InSessionLearningDecision({
    required this.learningStep,
    required this.graduated,
    required this.reinsertAfterCards,
    required this.requiredLearningSteps,
  });

  final int learningStep;
  final bool graduated;
  final int reinsertAfterCards;
  final int requiredLearningSteps;
}
