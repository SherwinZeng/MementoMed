package com.sherwinzeng.mementomed.education.application.session.runtime;

import java.util.List;

/**
 * Delayed persistence queue for feedback already accepted by the active Redis runtime.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface StudyFeedbackEventQueue {
    List<Event> read(int limit);

    void acknowledge(String recordId);

    int incrementRetry(String recordId);

    void clearRetry(String recordId);

    void deadLetter(Event event, String reason);

    record Event(String recordId, long acceptedVersion, StudySessionRuntime.FeedbackAcceptance acceptance) {
    }
}
