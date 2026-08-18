package com.sherwinzeng.mementomed.education.domain.session;

import org.springframework.stereotype.Component;

/**
 * Converts overdue review debt into a manageable daily review and new-word workload.
 *
 * <p>New-word quotas never accumulate across missed days. Moderate debt halves the current day's
 * new-word quota, while heavy debt pauses new words until reviews are brought under control.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Component
public class OverdueRecoveryPolicy {
    private static final int MIN_REVIEW_BATCH = 100;
    private static final int MAX_REVIEW_BATCH = 500;

    public DailyStudyLoad calculate(int dueReviewCount, int dailyNewWordTarget) {
        if (dueReviewCount < 0) {
            throw new IllegalArgumentException("dueReviewCount must not be negative");
        }
        if (dailyNewWordTarget <= 0) {
            throw new IllegalArgumentException("dailyNewWordTarget must be positive");
        }
        int reviewBatchLimit = Math.min(
                MAX_REVIEW_BATCH,
                Math.max(MIN_REVIEW_BATCH, dailyNewWordTarget * 4)
        );
        int scheduledReviews = Math.min(dueReviewCount, reviewBatchLimit);
        int newWordQuota;
        if (dueReviewCount <= dailyNewWordTarget) {
            newWordQuota = dailyNewWordTarget;
        } else if (dueReviewCount <= dailyNewWordTarget * 3) {
            newWordQuota = (dailyNewWordTarget + 1) / 2;
        } else {
            newWordQuota = 0;
        }
        return new DailyStudyLoad(dueReviewCount, scheduledReviews, newWordQuota);
    }
}
