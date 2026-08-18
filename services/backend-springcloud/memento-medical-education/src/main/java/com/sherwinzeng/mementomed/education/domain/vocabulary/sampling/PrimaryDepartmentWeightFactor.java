package com.sherwinzeng.mementomed.education.domain.vocabulary.sampling;

import org.springframework.stereotype.Component;

/**
 * Gives a moderate boost to the learner's primary clinical department.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Component
public class PrimaryDepartmentWeightFactor implements DepartmentWeightFactor {
    private static final double PRIMARY_DEPARTMENT_BOOST = 1.35;

    @Override
    public String code() {
        return "primary-department";
    }

    @Override
    public double calculate(DepartmentSamplingCandidate candidate, DepartmentSamplingState state) {
        return candidate.primaryDepartment() ? PRIMARY_DEPARTMENT_BOOST : 1.0;
    }
}
