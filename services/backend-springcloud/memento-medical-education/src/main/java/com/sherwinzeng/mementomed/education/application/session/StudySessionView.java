package com.sherwinzeng.mementomed.education.application.session;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/**
 * Complete daily study session returned to the learner application.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record StudySessionView(
        String sessionId,
        LocalDate studyDate,
        long planVersion,
        long sessionVersion,
        String status,
        int dailyNewWordTarget,
        int dueReviewCount,
        int reviewItemCount,
        int newItemCount,
        int completedItemCount,
        List<StudySessionCardView> cards,
        int cardPageSize,
        Integer nextCardPosition,
        boolean hasMoreCards,
        Instant createdAt,
        Instant completedAt
) {
    public StudySessionView {
        cards = List.copyOf(cards);
    }
}
