package com.sherwinzeng.mementomed.education.interfaces.rest.migration;

import jakarta.validation.constraints.NotNull;

import com.sherwinzeng.mementomed.education.domain.memory.MemoryAlgorithmCode;

/**
 * REST request for an asynchronous memory-algorithm conversion.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record RequestMemoryAlgorithmMigrationRequest(@NotNull MemoryAlgorithmCode targetAlgorithm) {
}
