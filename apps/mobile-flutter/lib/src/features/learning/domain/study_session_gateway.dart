import 'entities/study_feedback_outbox_snapshot.dart';
import 'entities/study_session_snapshot.dart';

/// Backend port used by the learning application layer.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
abstract interface class StudySessionGateway {
  Future<DailyStudySession> createOrGetToday();

  Future<StudySessionCardPage> getCards({
    required String sessionId,
    required int afterPosition,
    int limit = 10,
  });

  Future<StudyFeedbackBatchReceipt> submitFeedbackBatch(
    StudyFeedbackBatchEnvelope batch,
  );

  Future<StudyFeedbackBatchReceipt> getFeedbackBatch({
    required String sessionId,
    required String batchId,
  });
}

/// Stable failure categories exposed by the study-session gateway port.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
enum StudySessionGatewayFailure {
  authenticationRequired,
  connectivity,
  staleSession,
  conflict,
  serverUnavailable,
  invalidResponse,
}

/// Transport-independent failure raised by a study-session gateway adapter.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class StudySessionGatewayException implements Exception {
  const StudySessionGatewayException(
    this.message, {
    this.failure = StudySessionGatewayFailure.serverUnavailable,
    this.statusCode,
    this.cause,
  });

  final String message;
  final StudySessionGatewayFailure failure;
  final int? statusCode;
  final Object? cause;

  bool get authenticationRequired =>
      failure == StudySessionGatewayFailure.authenticationRequired;

  @override
  String toString() => message;
}
