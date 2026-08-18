package com.sherwinzeng.mementomed.education.domain.vocabulary.sampling;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalDepartment;

/**
 * Mutable allocation state scoped to one sampling calculation.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public final class DepartmentSamplingState {
    private final List<DepartmentSamplingCandidate> candidates;
    private final Map<MedicalDepartment, Integer> allocations = new EnumMap<>(MedicalDepartment.class);
    private final int totalRecentSelections;
    private final double totalPreferenceWeight;
    private int totalAllocated;

    DepartmentSamplingState(List<DepartmentSamplingCandidate> candidates) {
        this.candidates = List.copyOf(candidates);
        this.totalRecentSelections = candidates.stream()
                .mapToInt(DepartmentSamplingCandidate::recentSelectionCount)
                .sum();
        this.totalPreferenceWeight = candidates.stream()
                .mapToDouble(DepartmentSamplingCandidate::preferenceWeight)
                .sum();
    }

    public int allocationCount(MedicalDepartment department) {
        return allocations.getOrDefault(department, 0);
    }

    public int totalAllocated() {
        return totalAllocated;
    }

    public double targetShare(DepartmentSamplingCandidate candidate) {
        if (totalPreferenceWeight <= 0.0) {
            return 0.0;
        }
        return candidate.preferenceWeight() / totalPreferenceWeight;
    }

    public double observedShare(DepartmentSamplingCandidate candidate) {
        int denominator = totalRecentSelections + totalAllocated;
        if (denominator == 0) {
            return 0.0;
        }
        int numerator = candidate.recentSelectionCount() + allocationCount(candidate.department());
        return (double) numerator / denominator;
    }

    public int remainingCapacity(DepartmentSamplingCandidate candidate) {
        return candidate.remainingNewWordCount() - allocationCount(candidate.department());
    }

    void allocate(DepartmentSamplingCandidate candidate) {
        if (remainingCapacity(candidate) <= 0) {
            throw new IllegalStateException("Department has no remaining vocabulary: " + candidate.department().code());
        }
        allocations.merge(candidate.department(), 1, Integer::sum);
        totalAllocated++;
    }

    Map<MedicalDepartment, Integer> allocationSnapshot() {
        return Map.copyOf(allocations);
    }

    List<DepartmentSamplingCandidate> candidates() {
        return candidates;
    }
}
