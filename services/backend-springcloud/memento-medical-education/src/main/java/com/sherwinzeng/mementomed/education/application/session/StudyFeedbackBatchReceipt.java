package com.sherwinzeng.mementomed.education.application.session;

import java.time.Instant;

import com.sherwinzeng.mementomed.education.application.session.runtime.StudySessionRuntime;
import com.sherwinzeng.mementomed.education.domain.session.StudyFeedbackBatch;

/**
 * Durable receipt returned independently from asynchronous scheduling completion.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record StudyFeedbackBatchReceipt(
        String batchId,
        String sessionId,
        String status,
        int attemptCount,
        int acceptedCount,
        int duplicateCount,
        int retryCount,
        String failureReason,
        Instant receivedAt,
        Instant processedAt,
        long acceptedVersion,
        long persistedVersion
) {
    public static StudyFeedbackBatchReceipt from(StudyFeedbackBatch batch) {
        return new StudyFeedbackBatchReceipt(
                batch.batchId(),
                batch.sessionId(),
                batch.status().name(),
                batch.attempts().size(),
                batch.acceptedCount(),
                batch.duplicateCount(),
                batch.retryCount(),
                batch.failureReason(),
                batch.receivedAt(),
                batch.processedAt(),
                0,
                0
        );
    }

    public static StudyFeedbackBatchReceipt from(StudySessionRuntime.BatchReceipt receipt) {
        return new StudyFeedbackBatchReceipt(
                receipt.batchId(),
                receipt.sessionId(),
                receipt.status(),
                receipt.attemptCount(),
                receipt.acceptedCount(),
                receipt.duplicateCount(),
                receipt.retryCount(),
                receipt.failureReason(),
                receipt.receivedAt(),
                receipt.processedAt(),
                receipt.acceptedVersion(),
                receipt.persistedVersion()
        );
    }
}
