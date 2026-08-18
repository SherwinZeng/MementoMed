package com.sherwinzeng.mementomed.education.interfaces.rest.session;

import java.time.Duration;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import com.sherwinzeng.mementomed.education.application.session.FeedbackAttemptCommand;
import com.sherwinzeng.mementomed.education.domain.study.PracticeFeedback;

/**
 * One buffered study-card response in a feedback batch request.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record FeedbackAttemptRequest(
        @NotBlank @Size(max = 64) String attemptId,
        @NotBlank @Size(max = 80) String itemId,
        @jakarta.validation.constraints.Positive int presentationNumber,
        @NotNull PracticeFeedback feedback,
        @PositiveOrZero @Max(3_600_000) long responseDurationMillis,
        boolean hintUsed
) {
    FeedbackAttemptCommand toCommand() {
        return new FeedbackAttemptCommand(
                attemptId,
                itemId,
                presentationNumber,
                feedback,
                Duration.ofMillis(responseDurationMillis),
                hintUsed
        );
    }
}
