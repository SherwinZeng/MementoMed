package com.sherwinzeng.mementomed.education.application.session;

import java.util.List;

/**
 * Cursor page of immutable cards belonging to one persisted daily study session.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record StudySessionCardPage(
        String sessionId,
        int pageSize,
        int afterPosition,
        Integer nextCardPosition,
        boolean hasMore,
        List<StudySessionCardView> cards
) {
    public StudySessionCardPage {
        cards = List.copyOf(cards);
    }
}
