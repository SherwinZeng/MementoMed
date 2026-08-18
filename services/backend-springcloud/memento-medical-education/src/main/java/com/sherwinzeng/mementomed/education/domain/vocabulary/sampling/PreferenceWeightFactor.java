package com.sherwinzeng.mementomed.education.domain.vocabulary.sampling;

import org.springframework.stereotype.Component;

/**
 * Applies the learner's configured relative department preference.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Component
public class PreferenceWeightFactor implements DepartmentWeightFactor {
    @Override
    public String code() {
        return "preference";
    }

    @Override
    public double calculate(DepartmentSamplingCandidate candidate, DepartmentSamplingState state) {
        return candidate.preferenceWeight();
    }
}
