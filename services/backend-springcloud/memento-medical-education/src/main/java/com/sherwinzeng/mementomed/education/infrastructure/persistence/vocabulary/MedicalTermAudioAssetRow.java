package com.sherwinzeng.mementomed.education.infrastructure.persistence.vocabulary;

import lombok.Getter;
import lombok.Setter;

/**
 * Minimal persistence projection for an active canonical-term audio object.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
public class MedicalTermAudioAssetRow {
    private Long termId;
    private String objectKey;
}
