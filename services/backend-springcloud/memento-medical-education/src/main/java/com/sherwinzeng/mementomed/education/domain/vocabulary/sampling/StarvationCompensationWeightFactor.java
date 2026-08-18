package com.sherwinzeng.mementomed.education.domain.vocabulary.sampling;

import org.springframework.stereotype.Component;

/**
 * Gradually raises the chance of a department that has not received new vocabulary recently.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Component
public class StarvationCompensationWeightFactor implements DepartmentWeightFactor {
    private static final int MAX_COMPENSATED_DAYS = 30;
    private static final double DAILY_BOOST = 0.05;

    @Override
    public String code() {
        return "starvation-compensation";
    }

    @Override
    public double calculate(DepartmentSamplingCandidate candidate, DepartmentSamplingState state) {
        int compensatedDays = Math.min(candidate.daysSinceLastSelected(), MAX_COMPENSATED_DAYS);
        return 1.0 + compensatedDays * DAILY_BOOST;
    }
}
