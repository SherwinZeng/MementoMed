package com.sherwinzeng.mementomed.education.domain.vocabulary.sampling;

import org.springframework.stereotype.Component;

/**
 * Raises the probability of departments below their target recent share.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Component
public class DeficitCompensationWeightFactor implements DepartmentWeightFactor {
    private static final double DEFICIT_SENSITIVITY = 2.0;
    private static final double MINIMUM_FACTOR = 0.35;
    private static final double MAXIMUM_FACTOR = 3.0;

    @Override
    public String code() {
        return "distribution-deficit";
    }

    @Override
    public double calculate(DepartmentSamplingCandidate candidate, DepartmentSamplingState state) {
        double deficit = state.targetShare(candidate) - state.observedShare(candidate);
        double factor = Math.exp(DEFICIT_SENSITIVITY * deficit);
        return Math.max(MINIMUM_FACTOR, Math.min(MAXIMUM_FACTOR, factor));
    }
}
