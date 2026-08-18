import 'dart:async';
import 'dart:convert';

import 'package:crypto/crypto.dart';
import 'package:flutter_secure_storage/flutter_secure_storage.dart';

import '../domain/entities/study_feedback_outbox_snapshot.dart';
import '../domain/study_feedback_outbox.dart';

/// Secure, process-persistent implementation of the study feedback outbox.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class SecureStudyFeedbackOutbox implements StudyFeedbackOutbox {
  SecureStudyFeedbackOutbox({
    FlutterSecureStorage? secureStorage,
    StudyFeedbackOutboxScopeProvider? scopeProvider,
  }) : _secureStorage = secureStorage ?? const FlutterSecureStorage(),
       _scopeProvider = scopeProvider ?? (() => 'default');

  static const String _storageKey = 'memento_med.learning.feedback_outbox.v1';
  static const int _schemaVersion = 1;

  final FlutterSecureStorage _secureStorage;
  final StudyFeedbackOutboxScopeProvider _scopeProvider;
  Future<void> _operationTail = Future<void>.value();

  @override
  Future<StudyFeedbackOutboxSnapshot> read() {
    return _serialized(() => _readUnsafe(_storageKeyForCurrentScope()));
  }

  @override
  Future<void> append(StudyFeedbackAttempt attempt) {
    return _serialized(() async {
      final storageKey = _storageKeyForCurrentScope();
      final snapshot = await _readUnsafe(storageKey);
      final duplicate = snapshot
          .attemptsForSession(attempt.sessionId)
          .any((existing) => existing.attemptId == attempt.attemptId);
      if (duplicate) {
        return;
      }
      await _writeUnsafe(
        StudyFeedbackOutboxSnapshot(
          pendingAttempts: [...snapshot.pendingAttempts, attempt],
          batches: snapshot.batches,
        ),
        storageKey,
      );
    });
  }

  @override
  Future<StudyFeedbackBatchEnvelope?> stageBatch({
    required String batchId,
    required String sessionId,
    required int expectedSessionVersion,
    required int maxAttempts,
  }) {
    return _serialized(() async {
      final storageKey = _storageKeyForCurrentScope();
      final snapshot = await _readUnsafe(storageKey);
      final selected = snapshot.pendingAttempts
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
      await _writeUnsafe(
        StudyFeedbackOutboxSnapshot(
          pendingAttempts: snapshot.pendingAttempts.where(
            (attempt) => !selectedIds.contains(attempt.attemptId),
          ),
          batches: [...snapshot.batches, batch],
        ),
        storageKey,
      );
      return batch;
    });
  }

  @override
  Future<void> markAccepted(String batchId, String serverStatus) {
    return _updateBatch(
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
  Future<void> updateServerStatus(String batchId, String serverStatus) {
    return _updateBatch(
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
  Future<void> removeBatch(String batchId) {
    return _serialized(() async {
      final storageKey = _storageKeyForCurrentScope();
      final snapshot = await _readUnsafe(storageKey);
      await _writeUnsafe(
        StudyFeedbackOutboxSnapshot(
          pendingAttempts: snapshot.pendingAttempts,
          batches: snapshot.batches.where((batch) => batch.batchId != batchId),
        ),
        storageKey,
      );
    });
  }

  Future<void> _updateBatch(
    String batchId,
    StudyFeedbackBatchEnvelope Function(StudyFeedbackBatchEnvelope batch)
    update,
  ) {
    return _serialized(() async {
      final storageKey = _storageKeyForCurrentScope();
      final snapshot = await _readUnsafe(storageKey);
      await _writeUnsafe(
        StudyFeedbackOutboxSnapshot(
          pendingAttempts: snapshot.pendingAttempts,
          batches: snapshot.batches.map(
            (batch) => batch.batchId == batchId ? update(batch) : batch,
          ),
        ),
        storageKey,
      );
    });
  }

  Future<StudyFeedbackOutboxSnapshot> _readUnsafe(String storageKey) async {
    final raw = await _secureStorage.read(key: storageKey);
    if (raw == null || raw.isEmpty) {
      return const StudyFeedbackOutboxSnapshot.empty();
    }
    final decoded = jsonDecode(raw);
    if (decoded is! Map) {
      return const StudyFeedbackOutboxSnapshot.empty();
    }
    final json = Map<String, Object?>.from(decoded);
    if (json['schemaVersion'] != _schemaVersion) {
      return const StudyFeedbackOutboxSnapshot.empty();
    }
    final rawPending = json['pendingAttempts'];
    final rawBatches = json['batches'];
    return StudyFeedbackOutboxSnapshot(
      pendingAttempts: rawPending is List
          ? rawPending.whereType<Map>().map(
              (item) => StudyFeedbackAttempt.fromJson(
                Map<String, Object?>.from(item),
              ),
            )
          : const <StudyFeedbackAttempt>[],
      batches: rawBatches is List
          ? rawBatches.whereType<Map>().map(
              (item) => StudyFeedbackBatchEnvelope.fromJson(
                Map<String, Object?>.from(item),
              ),
            )
          : const <StudyFeedbackBatchEnvelope>[],
    );
  }

  Future<void> _writeUnsafe(
    StudyFeedbackOutboxSnapshot snapshot,
    String storageKey,
  ) async {
    if (snapshot.pendingAttempts.isEmpty && snapshot.batches.isEmpty) {
      await _secureStorage.delete(key: storageKey);
      return;
    }
    await _secureStorage.write(
      key: storageKey,
      value: jsonEncode({
        'schemaVersion': _schemaVersion,
        'pendingAttempts': snapshot.pendingAttempts
            .map((attempt) => attempt.toJson())
            .toList(),
        'batches': snapshot.batches.map((batch) => batch.toJson()).toList(),
      }),
    );
  }

  String _storageKeyForCurrentScope() {
    final scope = _scopeProvider().trim();
    final digest = sha256.convert(
      utf8.encode(scope.isEmpty ? 'anonymous' : scope),
    );
    return '$_storageKey.${digest.toString().substring(0, 16)}';
  }

  Future<T> _serialized<T>(Future<T> Function() operation) {
    final completer = Completer<T>();
    _operationTail = _operationTail.then((_) async {
      try {
        completer.complete(await operation());
      } catch (error, stackTrace) {
        completer.completeError(error, stackTrace);
      }
    });
    return completer.future;
  }
}

/// Supplies a stable account identifier without persisting identity in the key.
typedef StudyFeedbackOutboxScopeProvider = String Function();
