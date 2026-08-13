package com.sherwinzeng.mementomed.identity.infrastructure.alipay;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Enables typed Alipay login configuration for the identity infrastructure layer.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Configuration
@EnableConfigurationProperties(AlipayLoginProperties.class)
public class AlipayLoginConfiguration {
}
