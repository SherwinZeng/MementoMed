package com.sherwinzeng.mementomed.identity.infrastructure.persistence;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.OptimisticLockerInnerInterceptor;

/**
 * MyBatis-Plus infrastructure required by identity aggregate persistence.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Configuration
public class IdentityMyBatisConfiguration {
    /**
     * Enables optimistic locking for versioned identity aggregates.
     *
     * @return configured MyBatis-Plus interceptor chain
     */
    @Bean
    public MybatisPlusInterceptor identityMybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new OptimisticLockerInnerInterceptor());
        return interceptor;
    }
}
