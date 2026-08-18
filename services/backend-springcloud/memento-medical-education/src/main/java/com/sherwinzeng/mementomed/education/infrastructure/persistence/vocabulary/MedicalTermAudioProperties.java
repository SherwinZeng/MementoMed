package com.sherwinzeng.mementomed.education.infrastructure.persistence.vocabulary;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Getter;
import lombok.Setter;

/**
 * Learner-facing audio asset publication settings.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "memento.medical-education.speech")
public class MedicalTermAudioProperties {
    private String releaseChannel = "medical-vocabulary";
    private String publicAudioBaseUrl = "https://mingmingzeng.oss-cn-hangzhou.aliyuncs.com";
}
