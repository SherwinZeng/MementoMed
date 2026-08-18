import 'entities/study_feedback_outbox_snapshot.dart';

/// Persistent client outbox for answers that must survive process termination.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
abstract interface class StudyFeedbackOutbox {
  Future<StudyFeedbackOutboxSnapshot> read();

  Future<void> append(StudyFeedbackAttempt attempt);

  Future<StudyFeedbackBatchEnvelope?> stageBatch({
    required String batchId,
    required String sessionId,
    required int expectedSessionVersion,
    required int maxAttempts,
  });

  Future<void> markAccepted(String batchId, String serverStatus);

  Future<void> updateServerStatus(String batchId, String serverStatus);

  Future<void> removeBatch(String batchId);
}
