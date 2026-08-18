package com.sherwinzeng.mementomed.education.infrastructure.runtime;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Redis runtime and delayed persistence settings for active study sessions.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Component
@ConfigurationProperties(prefix = "memento.medical-education.study-runtime")
public class StudySessionRuntimeProperties {
    private String keyPrefix = "memento-med:education:study-runtime:";
    private Duration sessionTtl = Duration.ofHours(48);
    private Duration deliveryLease = Duration.ofMinutes(15);
    private int persistenceBatchSize = 200;
    private int maximumRetryCount = 8;

    public String getKeyPrefix() { return keyPrefix; }
    public void setKeyPrefix(String keyPrefix) { this.keyPrefix = keyPrefix; }
    public Duration getSessionTtl() { return sessionTtl; }
    public void setSessionTtl(Duration sessionTtl) { this.sessionTtl = sessionTtl; }
    public Duration getDeliveryLease() { return deliveryLease; }
    public void setDeliveryLease(Duration deliveryLease) { this.deliveryLease = deliveryLease; }
    public int getPersistenceBatchSize() { return persistenceBatchSize; }
    public void setPersistenceBatchSize(int persistenceBatchSize) { this.persistenceBatchSize = persistenceBatchSize; }
    public int getMaximumRetryCount() { return maximumRetryCount; }
    public void setMaximumRetryCount(int maximumRetryCount) { this.maximumRetryCount = maximumRetryCount; }
}
