package com.sherwinzeng.mementomed.identity.infrastructure.logging;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

import com.sherwinzeng.mementomed.common.logging.MementoServletRequestLoggingFilter;

/**
 * Request logging configuration for the identity service.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Configuration
public class IdentityRequestLoggingConfiguration {
    @Bean
    public FilterRegistrationBean<MementoServletRequestLoggingFilter> identityRequestLoggingFilter() {
        FilterRegistrationBean<MementoServletRequestLoggingFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new MementoServletRequestLoggingFilter("memento-identity"));
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE);
        registration.addUrlPatterns("/*");
        return registration;
    }
}
