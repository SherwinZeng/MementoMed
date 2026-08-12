package com.sherwinzeng.mementomed.education.application.vocabulary;

import com.sherwinzeng.mementomed.education.application.common.MessageLocalizer;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalTermDifficulty;

/**
 * Difficulty option exposed to App and H5 vocabulary screens.
 *
 * @author sherwinzeng <zengxiangruiit@gmail.com>
 * @param code stable difficulty code
 * @param messageKey backend i18n message key for the difficulty name
 * @param displayName localized difficulty name resolved by the backend
 * @param level ascending medical term difficulty level
 */
public record MedicalTermDifficultyOption(
        String code,
        String messageKey,
        String displayName,
        int level
) {
    /**
     * Builds an option from a medical term difficulty enum.
     *
     * @param difficulty medical term difficulty
     * @param messageLocalizer backend message localizer
     * @return difficulty option DTO
     */
    public static MedicalTermDifficultyOption from(
            MedicalTermDifficulty difficulty,
            MessageLocalizer messageLocalizer
    ) {
        return new MedicalTermDifficultyOption(
                difficulty.code(),
                difficulty.messageKey(),
                messageLocalizer.resolve(difficulty.messageKey()),
                difficulty.level()
        );
    }
}
