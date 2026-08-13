package com.sherwinzeng.mementomed.education.application.memory;

import com.sherwinzeng.mementomed.education.application.common.MessageLocalizer;
import com.sherwinzeng.mementomed.education.domain.memory.MemoryAlgorithmCode;

/**
 * Memory algorithm option exposed to App and H5 study settings.
 *
 * @author sherwinzeng <zengxiangruiit@gmail.com>
 * @param code stable memory algorithm code
 * @param messageKey backend i18n message key for the algorithm name
 * @param displayName localized algorithm name resolved by the backend
 * @param displayOrder ordering used by algorithm selection views
 */
public record MemoryAlgorithmOption(
        String code,
        String messageKey,
        String displayName,
        int displayOrder
) {
    /**
     * Builds an option from a supported memory algorithm.
     *
     * @param algorithmCode supported memory algorithm
     * @param messageLocalizer backend message localizer
     * @param displayOrder ordering used by the selection view
     * @return memory algorithm option DTO
     */
    public static MemoryAlgorithmOption from(
            MemoryAlgorithmCode algorithmCode,
            MessageLocalizer messageLocalizer,
            int displayOrder
    ) {
        return new MemoryAlgorithmOption(
                algorithmCode.code(),
                algorithmCode.messageKey(),
                messageLocalizer.resolve(algorithmCode.messageKey()),
                displayOrder
        );
    }
}
