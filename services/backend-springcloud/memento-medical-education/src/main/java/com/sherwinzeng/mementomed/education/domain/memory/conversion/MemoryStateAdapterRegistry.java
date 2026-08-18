package com.sherwinzeng.mementomed.education.domain.memory.conversion;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.sherwinzeng.mementomed.education.domain.memory.MemoryAlgorithmCode;

/**
 * Registry for algorithm-specific canonical state adapters.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Component
public class MemoryStateAdapterRegistry {
    private final Map<MemoryAlgorithmCode, MemoryStateAdapter> adapters;

    public MemoryStateAdapterRegistry(List<MemoryStateAdapter> adapters) {
        EnumMap<MemoryAlgorithmCode, MemoryStateAdapter> adapterIndex = new EnumMap<>(MemoryAlgorithmCode.class);
        for (MemoryStateAdapter adapter : adapters) {
            MemoryStateAdapter existing = adapterIndex.put(adapter.algorithmCode(), adapter);
            if (existing != null) {
                throw new IllegalStateException("Duplicate memory state adapter: " + adapter.algorithmCode().code());
            }
        }
        for (MemoryAlgorithmCode algorithmCode : MemoryAlgorithmCode.values()) {
            if (!adapterIndex.containsKey(algorithmCode)) {
                throw new IllegalStateException("Missing memory state adapter: " + algorithmCode.code());
            }
        }
        this.adapters = Map.copyOf(adapterIndex);
    }

    public MemoryStateAdapter resolve(MemoryAlgorithmCode algorithmCode) {
        MemoryStateAdapter adapter = adapters.get(algorithmCode);
        if (adapter == null) {
            throw new IllegalArgumentException("Unsupported memory state adapter: " + algorithmCode);
        }
        return adapter;
    }
}
