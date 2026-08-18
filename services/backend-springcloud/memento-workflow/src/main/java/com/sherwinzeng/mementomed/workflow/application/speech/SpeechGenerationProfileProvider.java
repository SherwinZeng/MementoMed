package com.sherwinzeng.mementomed.workflow.application.speech;

import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechConfiguration;

/**
 * Application port resolving the operator-configured TTS execution profile.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface SpeechGenerationProfileProvider {
    SpeechConfiguration currentConfiguration();
}
