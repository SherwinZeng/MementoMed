import 'package:memento_med_app/src/features/learning/domain/entities/study_feedback_outbox_snapshot.dart';
import 'package:memento_med_app/src/features/learning/domain/study_feedback_outbox.dart';

/// In-memory study outbox used by deterministic Flutter tests.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class MemoryStudyFeedbackOutbox implements StudyFeedbackOutbox {
  StudyFeedbackOutboxSnapshot _snapshot =
      const StudyFeedbackOutboxSnapshot.empty();

  @override
  Future<StudyFeedbackOutboxSnapshot> read() async => _snapshot;

  @override
  Future<void> append(StudyFeedbackAttempt attempt) async {
    _snapshot = StudyFeedbackOutboxSnapshot(
      pendingAttempts: [..._snapshot.pendingAttempts, attempt],
      batches: _snapshot.batches,
    );
  }

  @override
  Future<StudyFeedbackBatchEnvelope?> stageBatch({
    required String batchId,
    required String sessionId,
    required int expectedSessionVersion,
    required int maxAttempts,
  }) async {
    final selected = _snapshot.pendingAttempts
        .where((attempt) => attempt.sessionId == sessionId)
        .take(maxAttempts)
        .toList(growable: false);
    if (selected.isEmpty) {
      return null;
    }
    final selectedIds = selected.map((attempt) => attempt.attemptId).toSet();
    final batch = StudyFeedbackBatchEnvelope(
      batchId: batchId,
      sessionId: sessionId,
      expectedSessionVersion: expectedSessionVersion,
      deliveryState: StudyFeedbackDeliveryState.pendingUpload,
      serverStatus: '',
      attempts: selected,
    );
    _snapshot = StudyFeedbackOutboxSnapshot(
      pendingAttempts: _snapshot.pendingAttempts.where(
        (attempt) => !selectedIds.contains(attempt.attemptId),
      ),
      batches: [..._snapshot.batches, batch],
    );
    return batch;
  }

  @override
  Future<void> markAccepted(String batchId, String serverStatus) async {
    _replaceBatch(
      batchId,
      (batch) => batch.copyWith(
        deliveryState: serverStatus == 'DEAD_LETTER'
            ? StudyFeedbackDeliveryState.deadLetter
            : StudyFeedbackDeliveryState.accepted,
        serverStatus: serverStatus,
      ),
    );
  }

  @override
  Future<void> updateServerStatus(String batchId, String serverStatus) async {
    _replaceBatch(
      batchId,
      (batch) => batch.copyWith(
        deliveryState: serverStatus == 'DEAD_LETTER'
            ? StudyFeedbackDeliveryState.deadLetter
            : batch.deliveryState,
        serverStatus: serverStatus,
      ),
    );
  }

  @override
  Future<void> removeBatch(String batchId) async {
    _snapshot = StudyFeedbackOutboxSnapshot(
      pendingAttempts: _snapshot.pendingAttempts,
      batches: _snapshot.batches.where((batch) => batch.batchId != batchId),
    );
  }

  void _replaceBatch(
    String batchId,
    StudyFeedbackBatchEnvelope Function(StudyFeedbackBatchEnvelope batch)
    update,
  ) {
    _snapshot = StudyFeedbackOutboxSnapshot(
      pendingAttempts: _snapshot.pendingAttempts,
      batches: _snapshot.batches.map(
        (batch) => batch.batchId == batchId ? update(batch) : batch,
      ),
    );
  }
}
