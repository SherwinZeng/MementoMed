package com.sherwinzeng.mementomed.education.domain.memory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;

class MemorySchedulingPolicyRegistryTest {
    private final EbbinghausMemorySchedulingPolicy ebbinghausPolicy = new EbbinghausMemorySchedulingPolicy();
    private final Sm2MemorySchedulingPolicy sm2Policy = new Sm2MemorySchedulingPolicy();
    private final FsrsMemorySchedulingPolicy fsrsPolicy = new FsrsMemorySchedulingPolicy();

    @Test
    void resolvesPolicyByAlgorithmEnum() {
        MemorySchedulingPolicyRegistry registry = newRegistry();

        MemorySchedulingPolicy policy = registry.resolve(MemoryAlgorithmCode.FSRS);

        assertThat(policy).isSameAs(fsrsPolicy);
    }

    @Test
    void resolvesPolicyByPersistedAlgorithmCode() {
        MemorySchedulingPolicyRegistry registry = newRegistry();

        MemorySchedulingPolicy policy = registry.resolve("sm2");

        assertThat(policy).isSameAs(sm2Policy);
    }

    @Test
    void exposesSupportedAlgorithms() {
        MemorySchedulingPolicyRegistry registry = newRegistry();

        assertThat(registry.supportedAlgorithms()).containsExactlyInAnyOrder(
                MemoryAlgorithmCode.EBBINGHAUS,
                MemoryAlgorithmCode.SM2,
                MemoryAlgorithmCode.FSRS
        );
    }

    @Test
    void rejectsDuplicatePoliciesForSameAlgorithm() {
        assertThatThrownBy(() -> new MemorySchedulingPolicyRegistry(List.of(
                ebbinghausPolicy,
                sm2Policy,
                fsrsPolicy,
                new DuplicateEbbinghausMemorySchedulingPolicy()
        )))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Duplicate memory scheduling policy: ebbinghaus");
    }

    @Test
    void rejectsMissingPolicyForSupportedAlgorithm() {
        assertThatThrownBy(() -> new MemorySchedulingPolicyRegistry(List.of(ebbinghausPolicy, sm2Policy)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Missing memory scheduling policy: fsrs");
    }

    private MemorySchedulingPolicyRegistry newRegistry() {
        return new MemorySchedulingPolicyRegistry(List.of(ebbinghausPolicy, sm2Policy, fsrsPolicy));
    }

    private static class DuplicateEbbinghausMemorySchedulingPolicy extends EbbinghausMemorySchedulingPolicy {
    }
}
