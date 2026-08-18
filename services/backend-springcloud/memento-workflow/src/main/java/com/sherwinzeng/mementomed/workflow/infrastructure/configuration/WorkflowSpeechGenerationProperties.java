package com.sherwinzeng.mementomed.workflow.infrastructure.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import com.sherwinzeng.mementomed.workflow.application.speech.SpeechGenerationProfileProvider;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechConfiguration;

import lombok.Getter;
import lombok.Setter;

/**
 * Nacos-backed TTS generation profile supplied to the application through a DDD port.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "memento.workflow.speech.generation")
public class WorkflowSpeechGenerationProperties implements SpeechGenerationProfileProvider {
    private String provider = "aliyun";
    private String model = "cosyvoice-v3-flash";
    private String voice = "longxiaochun_v3";
    private String format = "mp3";
    private int sampleRate = 24000;

    @Override
    public SpeechConfiguration currentConfiguration() {
        return new SpeechConfiguration(provider, model, voice, format, sampleRate);
    }
}
