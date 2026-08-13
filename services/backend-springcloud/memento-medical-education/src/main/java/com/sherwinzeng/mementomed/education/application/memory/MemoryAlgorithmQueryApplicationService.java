package com.sherwinzeng.mementomed.education.application.memory;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.IntStream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sherwinzeng.mementomed.education.application.common.MessageLocalizer;
import com.sherwinzeng.mementomed.education.domain.memory.MemoryAlgorithmCode;
import com.sherwinzeng.mementomed.education.domain.memory.MemorySchedulingPolicyRegistry;

/**
 * Application service for querying memory algorithms available to medical learners.
 *
 * <p>The service uses the domain policy registry as the source of truth, then prepares localized
 * DTOs for App and H5 selection views.</p>
 *
 * @author sherwinzeng <zengxiangruiit@gmail.com>
 */
@Service
@Transactional(readOnly = true)
public class    MemoryAlgorithmQueryApplicationService {
    private final MemorySchedulingPolicyRegistry memorySchedulingPolicyRegistry;
    private final MessageLocalizer messageLocalizer;

    @Autowired
    public MemoryAlgorithmQueryApplicationService(
            MemorySchedulingPolicyRegistry memorySchedulingPolicyRegistry,
            MessageLocalizer messageLocalizer
    ) {
        this.memorySchedulingPolicyRegistry = Objects.requireNonNull(
                memorySchedulingPolicyRegistry,
                "memorySchedulingPolicyRegistry must not be null"
        );
        this.messageLocalizer = Objects.requireNonNull(messageLocalizer, "messageLocalizer must not be null");
    }

    /**
     * Lists memory algorithms currently registered for study scheduling.
     *
     * @return ordered algorithm options
     */
    public List<MemoryAlgorithmOption> listSupportedAlgorithmOptions() {
        Set<MemoryAlgorithmCode> supportedAlgorithms = memorySchedulingPolicyRegistry.supportedAlgorithms();
        List<MemoryAlgorithmCode> orderedAlgorithms = Arrays.stream(MemoryAlgorithmCode.values())
                .filter(supportedAlgorithms::contains)
                .toList();
        return IntStream.range(0, orderedAlgorithms.size())
                .mapToObj(index -> MemoryAlgorithmOption.from(
                        orderedAlgorithms.get(index),
                        messageLocalizer,
                        index + 1
                ))
                .toList();
    }
}
