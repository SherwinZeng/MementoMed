package com.sherwinzeng.mementomed.education.interfaces.rest.session;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import com.sherwinzeng.mementomed.education.application.session.SubmitFeedbackBatchCommand;

/**
 * REST request that flushes buffered learner feedback in one atomic call.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record SubmitFeedbackBatchRequest(
        @NotBlank @Size(max = 64) String batchId,
        @Positive long expectedSessionVersion,
        @NotNull @Size(min = 1, max = SubmitFeedbackBatchCommand.MAX_BATCH_SIZE) List<@Valid FeedbackAttemptRequest> attempts
) {
    SubmitFeedbackBatchCommand toCommand(Long learnerId, String sessionId) {
        return new SubmitFeedbackBatchCommand(
                learnerId,
                sessionId,
                batchId,
                expectedSessionVersion,
                attempts.stream().map(FeedbackAttemptRequest::toCommand).toList()
        );
    }
}
