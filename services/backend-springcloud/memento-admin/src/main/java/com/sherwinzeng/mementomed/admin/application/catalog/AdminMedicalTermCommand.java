package com.sherwinzeng.mementomed.admin.application.catalog;

/**
 * Administration command for canonical medical identity and speech-text configuration.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record AdminMedicalTermCommand(
        String englishTerm,
        String speechText,
        boolean enabled
) {
}
