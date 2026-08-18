package com.sherwinzeng.mementomed.education.domain.vocabulary.sampling;

import java.util.Objects;

import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalDepartment;

/**
 * Department-level input used to allocate new vocabulary for one study session.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param department medical department selected in the learner's study plan
 * @param preferenceWeight positive learner-configured relative preference
 * @param primaryDepartment whether this is the learner's primary department
 * @param recentSelectionCount new words allocated recently for distribution compensation
 * @param daysSinceLastSelected whole days since this department last received a new word
 * @param remainingNewWordCount unseen words still available in this department
 */
public record DepartmentSamplingCandidate(
        MedicalDepartment department,
        double preferenceWeight,
        boolean primaryDepartment,
        int recentSelectionCount,
        int daysSinceLastSelected,
        int remainingNewWordCount
) {
    public DepartmentSamplingCandidate {
        department = Objects.requireNonNull(department, "department must not be null");
        if (!Double.isFinite(preferenceWeight) || preferenceWeight <= 0.0) {
            throw new IllegalArgumentException("preferenceWeight must be positive and finite");
        }
        if (recentSelectionCount < 0) {
            throw new IllegalArgumentException("recentSelectionCount must not be negative");
        }
        if (daysSinceLastSelected < 0) {
            throw new IllegalArgumentException("daysSinceLastSelected must not be negative");
        }
        if (remainingNewWordCount < 0) {
            throw new IllegalArgumentException("remainingNewWordCount must not be negative");
        }
    }
}
