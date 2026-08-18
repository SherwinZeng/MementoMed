package com.sherwinzeng.mementomed.education.infrastructure.cache;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Runtime settings for medical-education read caches.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Component
@ConfigurationProperties(prefix = "memento.medical-education.cache")
public class MedicalEducationCacheProperties {
    private boolean enabled = true;
    private String keyPrefix = "memento-med:education:";
    private Duration medicalTermTtl = Duration.ofHours(6);

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getKeyPrefix() {
        return keyPrefix;
    }

    public void setKeyPrefix(String keyPrefix) {
        this.keyPrefix = keyPrefix;
    }

    public Duration getMedicalTermTtl() {
        return medicalTermTtl;
    }

    public void setMedicalTermTtl(Duration medicalTermTtl) {
        this.medicalTermTtl = medicalTermTtl;
    }
}
