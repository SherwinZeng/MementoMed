package com.sherwinzeng.mementomed.education.domain.vocabulary.sampling;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import org.springframework.stereotype.Component;

/**
 * Multiplies independent probability factors into one dynamic department weight.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Component
public class CompositeDepartmentWeightScorer {
    private final List<DepartmentWeightFactor> factors;

    public CompositeDepartmentWeightScorer(List<DepartmentWeightFactor> factors) {
        Objects.requireNonNull(factors, "factors must not be null");
        if (factors.isEmpty()) {
            throw new IllegalArgumentException("At least one department weight factor is required");
        }
        Set<String> factorCodes = new HashSet<>();
        for (DepartmentWeightFactor factor : factors) {
            Objects.requireNonNull(factor, "factor must not be null");
            if (!factorCodes.add(factor.code())) {
                throw new IllegalStateException("Duplicate department weight factor: " + factor.code());
            }
        }
        this.factors = factors.stream()
                .sorted(Comparator.comparing(DepartmentWeightFactor::code))
                .toList();
    }

    public double score(DepartmentSamplingCandidate candidate, DepartmentSamplingState state) {
        if (state.remainingCapacity(candidate) <= 0) {
            return 0.0;
        }
        double score = 1.0;
        for (DepartmentWeightFactor factor : factors) {
            double value = factor.calculate(candidate, state);
            if (!Double.isFinite(value) || value < 0.0) {
                throw new IllegalStateException("Invalid department weight from factor: " + factor.code());
            }
            score *= value;
            if (!Double.isFinite(score)) {
                throw new IllegalStateException("Department weight overflow after factor: " + factor.code());
            }
        }
        return score;
    }
}
