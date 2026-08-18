package com.sherwinzeng.mementomed.admin.infrastructure.logging;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

import com.sherwinzeng.mementomed.common.logging.MementoServletRequestLoggingFilter;

/**
 * Registers detailed metadata-only request logging for the administration service.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Configuration
public class AdminRequestLoggingConfiguration {
    @Bean
    public FilterRegistrationBean<MementoServletRequestLoggingFilter> adminRequestLoggingFilter() {
        FilterRegistrationBean<MementoServletRequestLoggingFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new MementoServletRequestLoggingFilter("memento-admin"));
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE);
        registration.addUrlPatterns("/*");
        return registration;
    }
}
