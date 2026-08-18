package com.sherwinzeng.mementomed.workflow.infrastructure.time;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Provides an injectable UTC clock for deterministic workflow state transitions.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Configuration
public class WorkflowTimeConfiguration {
    @Bean
    public Clock workflowClock() {
        return Clock.systemUTC();
    }
}
