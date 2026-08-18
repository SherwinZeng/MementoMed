package com.sherwinzeng.mementomed.education.domain.vocabulary.sampling;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.SplittableRandom;

import org.springframework.stereotype.Component;

import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalDepartment;

/**
 * Deterministic dynamic weighted sampling for new vocabulary allocation.
 *
 * <p>Due reviews remain ordered by their due time and never enter this probability model. After
 * every draw, distribution deficit and remaining capacity are recalculated before the next draw.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Component
public class DynamicWeightedDepartmentSamplingPolicy implements DepartmentSamplingPolicy {
    private final CompositeDepartmentWeightScorer scorer;

    public DynamicWeightedDepartmentSamplingPolicy(CompositeDepartmentWeightScorer scorer) {
        this.scorer = Objects.requireNonNull(scorer, "scorer must not be null");
    }

    @Override
    public DepartmentSamplingResult sample(DepartmentSamplingContext context) {
        Objects.requireNonNull(context, "context must not be null");
        List<DepartmentSamplingCandidate> candidates = context.candidates().stream()
                .filter(candidate -> candidate.remainingNewWordCount() > 0)
                .sorted(Comparator.comparing(candidate -> candidate.department().code()))
                .toList();
        DepartmentSamplingState state = new DepartmentSamplingState(candidates);
        Map<MedicalDepartment, BigDecimal> initialProbabilities = probabilities(candidates, state);
        int availableCount = candidates.stream()
                .mapToInt(DepartmentSamplingCandidate::remainingNewWordCount)
                .sum();
        int allocationLimit = Math.min(context.requestedCount(), availableCount);
        SplittableRandom random = new SplittableRandom(deterministicSeed(context));
        List<MedicalDepartment> sequence = new ArrayList<>(allocationLimit);

        while (sequence.size() < allocationLimit) {
            DepartmentSamplingCandidate selected = select(candidates, state, random);
            state.allocate(selected);
            sequence.add(selected.department());
        }
        return new DepartmentSamplingResult(sequence, state.allocationSnapshot(), initialProbabilities);
    }

    private DepartmentSamplingCandidate select(
            List<DepartmentSamplingCandidate> candidates,
            DepartmentSamplingState state,
            SplittableRandom random
    ) {
        double totalWeight = 0.0;
        double[] weights = new double[candidates.size()];
        for (int index = 0; index < candidates.size(); index++) {
            weights[index] = scorer.score(candidates.get(index), state);
            totalWeight += weights[index];
        }
        if (totalWeight <= 0.0) {
            return candidates.stream()
                    .filter(candidate -> state.remainingCapacity(candidate) > 0)
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("No department has remaining vocabulary"));
        }

        double draw = random.nextDouble(totalWeight);
        double cumulativeWeight = 0.0;
        DepartmentSamplingCandidate fallback = null;
        for (int index = 0; index < candidates.size(); index++) {
            if (weights[index] <= 0.0) {
                continue;
            }
            fallback = candidates.get(index);
            cumulativeWeight += weights[index];
            if (draw < cumulativeWeight) {
                return candidates.get(index);
            }
        }
        return fallback;
    }

    private Map<MedicalDepartment, BigDecimal> probabilities(
            List<DepartmentSamplingCandidate> candidates,
            DepartmentSamplingState state
    ) {
        Map<MedicalDepartment, Double> weights = new EnumMap<>(MedicalDepartment.class);
        double totalWeight = 0.0;
        for (DepartmentSamplingCandidate candidate : candidates) {
            double weight = scorer.score(candidate, state);
            weights.put(candidate.department(), weight);
            totalWeight += weight;
        }
        Map<MedicalDepartment, BigDecimal> probabilities = new EnumMap<>(MedicalDepartment.class);
        if (totalWeight <= 0.0) {
            return probabilities;
        }
        for (Map.Entry<MedicalDepartment, Double> entry : weights.entrySet()) {
            probabilities.put(
                    entry.getKey(),
                    BigDecimal.valueOf(entry.getValue() / totalWeight)
                            .setScale(6, RoundingMode.HALF_UP)
                            .stripTrailingZeros()
            );
        }
        return probabilities;
    }

    private long deterministicSeed(DepartmentSamplingContext context) {
        String seedMaterial = context.learnerId()
                + "|" + context.studyDate()
                + "|" + context.planVersion()
                + "|" + context.sessionSequence();
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(seedMaterial.getBytes(StandardCharsets.UTF_8));
            return ByteBuffer.wrap(digest).getLong();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is required for deterministic sampling", ex);
        }
    }
}
