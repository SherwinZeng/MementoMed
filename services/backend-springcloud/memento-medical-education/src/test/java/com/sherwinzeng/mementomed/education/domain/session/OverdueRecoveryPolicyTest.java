package com.sherwinzeng.mementomed.education.domain.session;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class OverdueRecoveryPolicyTest {
    private final OverdueRecoveryPolicy policy = new OverdueRecoveryPolicy();

    @Test
    void keepsTheDailyTargetWhenReviewDebtIsSmall() {
        assertThat(policy.calculate(50, 50)).isEqualTo(new DailyStudyLoad(50, 50, 50));
    }

    @Test
    void halvesNewWordsInsteadOfAccumulatingMissedDays() {
        assertThat(policy.calculate(120, 50)).isEqualTo(new DailyStudyLoad(120, 120, 25));
    }

    @Test
    void pausesNewWordsAndCapsAnOverwhelmingReviewBatch() {
        assertThat(policy.calculate(900, 50)).isEqualTo(new DailyStudyLoad(900, 200, 0));
    }
}
