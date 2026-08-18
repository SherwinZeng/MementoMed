package com.sherwinzeng.mementomed.education.domain.memory.conversion;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Registry invariant tests for memory-state adapters.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class MemoryStateAdapterRegistryTest {
    @Test
    void rejectsMissingAdapterForSupportedAlgorithm() {
        assertThatThrownBy(() -> new MemoryStateAdapterRegistry(List.of(
                new EbbinghausMemoryStateAdapter(),
                new Sm2MemoryStateAdapter()
        )))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Missing memory state adapter: fsrs");
    }

    @Test
    void rejectsDuplicateAdapterForAlgorithm() {
        assertThatThrownBy(() -> new MemoryStateAdapterRegistry(List.of(
                new EbbinghausMemoryStateAdapter(),
                new Sm2MemoryStateAdapter(),
                new FsrsMemoryStateAdapter(),
                new FsrsMemoryStateAdapter()
        )))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Duplicate memory state adapter: fsrs");
    }
}
