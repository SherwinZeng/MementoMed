import 'study_session_snapshot.dart';

/// One locally durable answer waiting for backend acknowledgement.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class StudyFeedbackAttempt {
  const StudyFeedbackAttempt({
    required this.attemptId,
    required this.sessionId,
    required this.expectedSessionVersion,
    required this.itemId,
    this.presentationNumber = 1,
    required this.feedback,
    required this.responseDurationMillis,
    required this.hintUsed,
    required this.answeredAt,
  });

  factory StudyFeedbackAttempt.fromJson(Map<String, Object?> json) {
    return StudyFeedbackAttempt(
      attemptId: json['attemptId'] as String? ?? '',
      sessionId: json['sessionId'] as String? ?? '',
      expectedSessionVersion:
          (json['expectedSessionVersion'] as num?)?.toInt() ?? 1,
      itemId: json['itemId'] as String? ?? '',
      presentationNumber: (json['presentationNumber'] as num?)?.toInt() ?? 1,
      feedback: StudyCardFeedback.values.firstWhere(
        (value) => value.apiValue == json['feedback'],
        orElse: () => StudyCardFeedback.again,
      ),
      responseDurationMillis:
          (json['responseDurationMillis'] as num?)?.toInt() ?? 0,
      hintUsed: json['hintUsed'] == true,
      answeredAt:
          DateTime.tryParse(json['answeredAt'] as String? ?? '') ??
          DateTime.fromMillisecondsSinceEpoch(0, isUtc: true),
    );
  }

  final String attemptId;
  final String sessionId;
  final int expectedSessionVersion;
  final String itemId;
  final int presentationNumber;
  final StudyCardFeedback feedback;
  final int responseDurationMillis;
  final bool hintUsed;
  final DateTime answeredAt;

  Map<String, Object?> toJson() {
    return {
      'attemptId': attemptId,
      'sessionId': sessionId,
      'expectedSessionVersion': expectedSessionVersion,
      'itemId': itemId,
      'presentationNumber': presentationNumber,
      'feedback': feedback.apiValue,
      'responseDurationMillis': responseDurationMillis,
      'hintUsed': hintUsed,
      'answeredAt': answeredAt.toUtc().toIso8601String(),
    };
  }
}

/// Client-side delivery state for a staged feedback batch.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
enum StudyFeedbackDeliveryState { pendingUpload, accepted, deadLetter }

/// A feedback batch whose identifier remains stable across every retry.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class StudyFeedbackBatchEnvelope {
  StudyFeedbackBatchEnvelope({
    required this.batchId,
    required this.sessionId,
    required this.expectedSessionVersion,
    required this.deliveryState,
    required this.serverStatus,
    required Iterable<StudyFeedbackAttempt> attempts,
  }) : attempts = List.unmodifiable(attempts);

  factory StudyFeedbackBatchEnvelope.fromJson(Map<String, Object?> json) {
    final rawAttempts = json['attempts'];
    return StudyFeedbackBatchEnvelope(
      batchId: json['batchId'] as String? ?? '',
      sessionId: json['sessionId'] as String? ?? '',
      expectedSessionVersion:
          (json['expectedSessionVersion'] as num?)?.toInt() ?? 1,
      deliveryState: StudyFeedbackDeliveryState.values.firstWhere(
        (value) => value.name == json['deliveryState'],
        orElse: () => StudyFeedbackDeliveryState.pendingUpload,
      ),
      serverStatus: json['serverStatus'] as String? ?? '',
      attempts: rawAttempts is List
          ? rawAttempts.whereType<Map>().map(
              (attempt) => StudyFeedbackAttempt.fromJson(
                Map<String, Object?>.from(attempt),
              ),
            )
          : const <StudyFeedbackAttempt>[],
    );
  }

  final String batchId;
  final String sessionId;
  final int expectedSessionVersion;
  final StudyFeedbackDeliveryState deliveryState;
  final String serverStatus;
  final List<StudyFeedbackAttempt> attempts;

  StudyFeedbackBatchEnvelope copyWith({
    StudyFeedbackDeliveryState? deliveryState,
    String? serverStatus,
  }) {
    return StudyFeedbackBatchEnvelope(
      batchId: batchId,
      sessionId: sessionId,
      expectedSessionVersion: expectedSessionVersion,
      deliveryState: deliveryState ?? this.deliveryState,
      serverStatus: serverStatus ?? this.serverStatus,
      attempts: attempts,
    );
  }

  Map<String, Object?> toJson() {
    return {
      'batchId': batchId,
      'sessionId': sessionId,
      'expectedSessionVersion': expectedSessionVersion,
      'deliveryState': deliveryState.name,
      'serverStatus': serverStatus,
      'attempts': attempts.map((attempt) => attempt.toJson()).toList(),
    };
  }
}

/// Entire durable feedback outbox restored after an app restart.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class StudyFeedbackOutboxSnapshot {
  StudyFeedbackOutboxSnapshot({
    required Iterable<StudyFeedbackAttempt> pendingAttempts,
    required Iterable<StudyFeedbackBatchEnvelope> batches,
  }) : pendingAttempts = List.unmodifiable(pendingAttempts),
       batches = List.unmodifiable(batches);

  const StudyFeedbackOutboxSnapshot.empty()
    : pendingAttempts = const [],
      batches = const [];

  final List<StudyFeedbackAttempt> pendingAttempts;
  final List<StudyFeedbackBatchEnvelope> batches;

  Iterable<StudyFeedbackAttempt> attemptsForSession(String sessionId) sync* {
    yield* pendingAttempts.where((attempt) => attempt.sessionId == sessionId);
    for (final batch in batches.where(
      (candidate) => candidate.sessionId == sessionId,
    )) {
      yield* batch.attempts;
    }
  }
}

/// Durable server receipt for one asynchronously processed feedback batch.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class StudyFeedbackBatchReceipt {
  const StudyFeedbackBatchReceipt({
    required this.batchId,
    required this.sessionId,
    required this.status,
    required this.attemptCount,
    required this.acceptedCount,
    required this.duplicateCount,
    required this.retryCount,
    required this.failureReason,
    this.acceptedVersion = 0,
    this.persistedVersion = 0,
  });

  factory StudyFeedbackBatchReceipt.fromJson(Map<String, Object?> json) {
    int number(String key) => (json[key] as num?)?.toInt() ?? 0;
    return StudyFeedbackBatchReceipt(
      batchId: json['batchId'] as String? ?? '',
      sessionId: json['sessionId'] as String? ?? '',
      status: json['status'] as String? ?? '',
      attemptCount: number('attemptCount'),
      acceptedCount: number('acceptedCount'),
      duplicateCount: number('duplicateCount'),
      retryCount: number('retryCount'),
      failureReason: json['failureReason'] as String? ?? '',
      acceptedVersion: number('acceptedVersion'),
      persistedVersion: number('persistedVersion'),
    );
  }

  final String batchId;
  final String sessionId;
  final String status;
  final int attemptCount;
  final int acceptedCount;
  final int duplicateCount;
  final int retryCount;
  final String failureReason;
  final int acceptedVersion;
  final int persistedVersion;

  bool get processed => status == 'PROCESSED' || status == 'PERSISTED';
  bool get deadLetter => status == 'DEAD_LETTER';
}
