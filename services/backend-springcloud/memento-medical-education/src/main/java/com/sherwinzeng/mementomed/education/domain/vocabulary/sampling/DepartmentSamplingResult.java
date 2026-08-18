package com.sherwinzeng.mementomed.education.domain.vocabulary.sampling;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalDepartment;

/**
 * Auditable department allocation for one batch of new vocabulary.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param departmentSequence selected department for every new-word slot in order
 * @param allocationCounts final number of slots allocated to each department
 * @param initialProbabilities normalized probability before the first draw
 */
public record DepartmentSamplingResult(
        List<MedicalDepartment> departmentSequence,
        Map<MedicalDepartment, Integer> allocationCounts,
        Map<MedicalDepartment, BigDecimal> initialProbabilities
) {
    public DepartmentSamplingResult {
        departmentSequence = List.copyOf(departmentSequence);
        allocationCounts = Map.copyOf(allocationCounts);
        initialProbabilities = Map.copyOf(initialProbabilities);
    }

    public int allocatedCount() {
        return departmentSequence.size();
    }
}
