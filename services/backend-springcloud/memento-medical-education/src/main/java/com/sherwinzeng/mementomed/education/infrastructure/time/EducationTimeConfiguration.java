package com.sherwinzeng.mementomed.education.infrastructure.time;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Time source configuration for deterministic education application services.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Configuration
public class EducationTimeConfiguration {
    @Bean
    public Clock educationClock() {
        return Clock.systemUTC();
    }
}
