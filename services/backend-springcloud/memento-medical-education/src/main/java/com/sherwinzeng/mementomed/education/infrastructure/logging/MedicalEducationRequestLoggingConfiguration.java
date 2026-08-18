package com.sherwinzeng.mementomed.education.infrastructure.logging;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

import com.sherwinzeng.mementomed.common.logging.MementoServletRequestLoggingFilter;

/**
 * Request logging configuration for the medical education service.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Configuration
public class MedicalEducationRequestLoggingConfiguration {
    @Bean
    public FilterRegistrationBean<MementoServletRequestLoggingFilter> medicalEducationRequestLoggingFilter() {
        FilterRegistrationBean<MementoServletRequestLoggingFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new MementoServletRequestLoggingFilter("memento-medical-education"));
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE);
        registration.addUrlPatterns("/*");
        return registration;
    }
}
