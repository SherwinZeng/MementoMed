package com.sherwinzeng.mementomed.education.domain.session;

/**
 * Daily workload calculated from review debt and the learner's new-word target.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record DailyStudyLoad(
        int dueReviewCount,
        int scheduledReviewCount,
        int newWordQuota
) {
    public DailyStudyLoad {
        if (dueReviewCount < 0 || scheduledReviewCount < 0 || newWordQuota < 0) {
            throw new IllegalArgumentException("Daily study load counts must not be negative");
        }
        if (scheduledReviewCount > dueReviewCount) {
            throw new IllegalArgumentException("scheduledReviewCount must not exceed dueReviewCount");
        }
    }
}
