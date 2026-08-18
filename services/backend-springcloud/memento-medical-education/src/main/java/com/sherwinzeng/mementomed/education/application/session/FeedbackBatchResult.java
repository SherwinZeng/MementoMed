package com.sherwinzeng.mementomed.education.application.session;

import java.util.List;

import com.sherwinzeng.mementomed.education.domain.session.StudySession;

/**
 * Atomic result returned after a study feedback batch has been merged.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record FeedbackBatchResult(
        String batchId,
        StudySession session,
        int acceptedCount,
        int duplicateCount,
        List<FeedbackAttemptResult> attempts
) {
    public FeedbackBatchResult {
        attempts = List.copyOf(attempts);
    }
}
