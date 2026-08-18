package com.sherwinzeng.mementomed.education.domain.vocabulary.sampling;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalDepartment;

/**
 * Stable context for one deterministic new-vocabulary allocation.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param learnerId learner identifier
 * @param studyDate learner-local study date
 * @param planVersion persisted study-plan version
 * @param sessionSequence sequence of the allocation within the study date
 * @param requestedCount requested number of new words
 * @param candidates selected departments and their current allocation inputs
 */
public record DepartmentSamplingContext(
        long learnerId,
        LocalDate studyDate,
        long planVersion,
        int sessionSequence,
        int requestedCount,
        List<DepartmentSamplingCandidate> candidates
) {
    public DepartmentSamplingContext {
        if (learnerId <= 0) {
            throw new IllegalArgumentException("learnerId must be positive");
        }
        studyDate = Objects.requireNonNull(studyDate, "studyDate must not be null");
        if (planVersion < 0) {
            throw new IllegalArgumentException("planVersion must not be negative");
        }
        if (sessionSequence < 0) {
            throw new IllegalArgumentException("sessionSequence must not be negative");
        }
        if (requestedCount < 0) {
            throw new IllegalArgumentException("requestedCount must not be negative");
        }
        candidates = List.copyOf(Objects.requireNonNull(candidates, "candidates must not be null"));
        requireUniqueDepartments(candidates);
    }

    private static void requireUniqueDepartments(List<DepartmentSamplingCandidate> candidates) {
        Set<MedicalDepartment> departments = new HashSet<>();
        for (DepartmentSamplingCandidate candidate : candidates) {
            Objects.requireNonNull(candidate, "candidate must not be null");
            if (!departments.add(candidate.department())) {
                throw new IllegalArgumentException("Duplicate department candidate: " + candidate.department().code());
            }
        }
    }
}
