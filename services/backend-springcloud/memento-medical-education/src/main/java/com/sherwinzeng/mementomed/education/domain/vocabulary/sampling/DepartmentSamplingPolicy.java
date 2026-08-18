package com.sherwinzeng.mementomed.education.domain.vocabulary.sampling;

/**
 * Strategy for allocating new vocabulary across selected medical departments.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface DepartmentSamplingPolicy {
    DepartmentSamplingResult sample(DepartmentSamplingContext context);
}
