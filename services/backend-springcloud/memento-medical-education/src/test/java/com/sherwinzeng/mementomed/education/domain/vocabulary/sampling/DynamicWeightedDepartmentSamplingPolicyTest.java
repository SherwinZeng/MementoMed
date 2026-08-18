package com.sherwinzeng.mementomed.education.domain.vocabulary.sampling;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalDepartment;

/**
 * Behavioral tests for deterministic dynamic department probability sampling.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class DynamicWeightedDepartmentSamplingPolicyTest {
    private final DynamicWeightedDepartmentSamplingPolicy samplingPolicy = new DynamicWeightedDepartmentSamplingPolicy(
            new CompositeDepartmentWeightScorer(List.of(
                    new PreferenceWeightFactor(),
                    new PrimaryDepartmentWeightFactor(),
                    new DeficitCompensationWeightFactor(),
                    new StarvationCompensationWeightFactor()
            ))
    );

    @Test
    void producesTheSameAllocationForTheSameStableContext() {
        DepartmentSamplingContext context = context(50, candidates());

        DepartmentSamplingResult first = samplingPolicy.sample(context);
        DepartmentSamplingResult second = samplingPolicy.sample(context);

        assertThat(second.departmentSequence()).isEqualTo(first.departmentSequence());
        assertThat(second.allocationCounts()).isEqualTo(first.allocationCounts());
        assertThat(first.allocatedCount()).isEqualTo(50);
    }

    @Test
    void candidateInputOrderDoesNotChangeTheAllocation() {
        List<DepartmentSamplingCandidate> reversed = new ArrayList<>(candidates());
        java.util.Collections.reverse(reversed);

        DepartmentSamplingResult original = samplingPolicy.sample(context(50, candidates()));
        DepartmentSamplingResult reordered = samplingPolicy.sample(context(50, reversed));

        assertThat(reordered.departmentSequence()).isEqualTo(original.departmentSequence());
    }

    @Test
    void neverSelectsEmptyDepartmentOrExceedsRemainingInventory() {
        List<DepartmentSamplingCandidate> candidates = List.of(
                candidate(MedicalDepartment.CARDIOVASCULAR_MEDICINE, 1.0, true, 0, 1, 3),
                candidate(MedicalDepartment.NEUROLOGY, 1.0, false, 0, 2, 0),
                candidate(MedicalDepartment.LABORATORY_MEDICINE, 1.0, false, 0, 3, 2)
        );

        DepartmentSamplingResult result = samplingPolicy.sample(context(20, candidates));

        assertThat(result.allocatedCount()).isEqualTo(5);
        assertThat(result.departmentSequence()).doesNotContain(MedicalDepartment.NEUROLOGY);
        assertThat(result.allocationCounts().get(MedicalDepartment.CARDIOVASCULAR_MEDICINE)).isEqualTo(3);
        assertThat(result.allocationCounts().get(MedicalDepartment.LABORATORY_MEDICINE)).isEqualTo(2);
        assertThat(result.initialProbabilities()).doesNotContainKey(MedicalDepartment.NEUROLOGY);
    }

    @Test
    void givesUnderrepresentedDepartmentHigherInitialProbability() {
        List<DepartmentSamplingCandidate> candidates = List.of(
                candidate(MedicalDepartment.CARDIOVASCULAR_MEDICINE, 1.0, false, 18, 0, 100),
                candidate(MedicalDepartment.NEUROLOGY, 1.0, false, 2, 8, 100)
        );

        DepartmentSamplingResult result = samplingPolicy.sample(context(10, candidates));

        assertThat(result.initialProbabilities().get(MedicalDepartment.NEUROLOGY))
                .isGreaterThan(result.initialProbabilities().get(MedicalDepartment.CARDIOVASCULAR_MEDICINE));
        assertThat(result.allocationCounts().getOrDefault(MedicalDepartment.NEUROLOGY, 0))
                .isGreaterThan(result.allocationCounts().getOrDefault(MedicalDepartment.CARDIOVASCULAR_MEDICINE, 0));
    }

    @Test
    void rejectsDuplicateDepartmentCandidates() {
        DepartmentSamplingCandidate duplicate = candidate(
                MedicalDepartment.NEUROLOGY,
                1.0,
                false,
                0,
                0,
                100
        );

        assertThatThrownBy(() -> context(10, List.of(duplicate, duplicate)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Duplicate department candidate: neurology");
    }

    private DepartmentSamplingContext context(int requestedCount, List<DepartmentSamplingCandidate> candidates) {
        return new DepartmentSamplingContext(
                1001L,
                LocalDate.of(2026, 8, 17),
                3L,
                1,
                requestedCount,
                candidates
        );
    }

    private List<DepartmentSamplingCandidate> candidates() {
        return List.of(
                candidate(MedicalDepartment.CARDIOVASCULAR_MEDICINE, 1.5, true, 20, 0, 100),
                candidate(MedicalDepartment.NEUROLOGY, 1.0, false, 8, 3, 100),
                candidate(MedicalDepartment.LABORATORY_MEDICINE, 0.8, false, 4, 5, 100),
                candidate(MedicalDepartment.MEDICAL_IMAGING, 0.7, false, 3, 7, 100)
        );
    }

    private DepartmentSamplingCandidate candidate(
            MedicalDepartment department,
            double preferenceWeight,
            boolean primaryDepartment,
            int recentSelectionCount,
            int daysSinceLastSelected,
            int remainingNewWordCount
    ) {
        return new DepartmentSamplingCandidate(
                department,
                preferenceWeight,
                primaryDepartment,
                recentSelectionCount,
                daysSinceLastSelected,
                remainingNewWordCount
        );
    }
}
