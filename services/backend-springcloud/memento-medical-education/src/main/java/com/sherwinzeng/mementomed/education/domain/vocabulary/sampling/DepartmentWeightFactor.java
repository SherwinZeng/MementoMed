package com.sherwinzeng.mementomed.education.domain.vocabulary.sampling;

/**
 * One independently replaceable factor in the dynamic department probability model.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface DepartmentWeightFactor {
    String code();

    double calculate(DepartmentSamplingCandidate candidate, DepartmentSamplingState state);
}
