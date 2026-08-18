package com.sherwinzeng.mementomed.education.domain.memory;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Registry that resolves the selected memory scheduling strategy for medical study progress.
 *
 * <p>The registry is the single lookup point for application services. It keeps the practice
 * workflow independent of concrete algorithms such as Ebbinghaus, SM-2, or FSRS, and fails fast
 * when an algorithm enum is added without a matching policy implementation.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Component
public class MemorySchedulingPolicyRegistry {
    private final Map<MemoryAlgorithmCode, MemorySchedulingPolicy> policies;

    /**
     * Builds the registry from all Spring-managed memory scheduling policies.
     *
     * @param policies available policy implementations
     */
    @Autowired
    public MemorySchedulingPolicyRegistry(List<MemorySchedulingPolicy> policies) {
        Objects.requireNonNull(policies, "policies must not be null");
        this.policies = Map.copyOf(indexPolicies(policies));
        validateAllAlgorithmsRegistered();
    }

    /**
     * Resolves a policy from the persisted algorithm code.
     *
     * @param algorithmCode stable algorithm code stored in learner progress
     * @return matching memory scheduling policy
     */
    public MemorySchedulingPolicy resolve(String algorithmCode) {
        return resolve(MemoryAlgorithmCode.fromCode(algorithmCode));
    }

    /**
     * Resolves a policy from the domain algorithm enum.
     *
     * @param algorithmCode selected memory algorithm
     * @return matching memory scheduling policy
     */
    public MemorySchedulingPolicy resolve(MemoryAlgorithmCode algorithmCode) {
        Objects.requireNonNull(algorithmCode, "algorithmCode must not be null");
        MemorySchedulingPolicy policy = policies.get(algorithmCode);
        if (policy == null) {
            throw new IllegalStateException("Missing memory scheduling policy: " + algorithmCode.code());
        }
        return policy;
    }

    /**
     * Returns the algorithms currently available to medical learners.
     *
     * @return immutable set of supported algorithm codes
     */
    public Set<MemoryAlgorithmCode> supportedAlgorithms() {
        return policies.keySet();
    }

    private Map<MemoryAlgorithmCode, MemorySchedulingPolicy> indexPolicies(
            List<MemorySchedulingPolicy> policyList
    ) {
        Map<MemoryAlgorithmCode, MemorySchedulingPolicy> indexedPolicies = new EnumMap<>(MemoryAlgorithmCode.class);
        for (MemorySchedulingPolicy policy : policyList) {
            Objects.requireNonNull(policy, "policy must not be null");
            MemoryAlgorithmCode algorithmCode = Objects.requireNonNull(
                    policy.algorithmCode(),
                    "policy algorithmCode must not be null"
            );
            MemorySchedulingPolicy existingPolicy = indexedPolicies.putIfAbsent(algorithmCode, policy);
            if (existingPolicy != null) {
                throw new IllegalStateException("Duplicate memory scheduling policy: " + algorithmCode.code());
            }
        }
        return indexedPolicies;
    }

    private void validateAllAlgorithmsRegistered() {
        for (MemoryAlgorithmCode algorithmCode : MemoryAlgorithmCode.values()) {
            if (!policies.containsKey(algorithmCode)) {
                throw new IllegalStateException("Missing memory scheduling policy: " + algorithmCode.code());
            }
        }
    }
}
