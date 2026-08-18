package com.sherwinzeng.mementomed.workflow.infrastructure.datasource;

import java.util.LinkedHashMap;
import java.util.Map;

import javax.sql.DataSource;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.util.Assert;

/**
 * Builds the workflow routing datasource without granting one shared database superuser.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Configuration
@EnableConfigurationProperties(WorkflowDataSourceProperties.class)
public class WorkflowDataSourceConfiguration {
    @Bean
    @Primary
    public DataSource workflowRoutingDataSource(WorkflowDataSourceProperties properties) {
        Assert.hasText(properties.getPrimary(), "Workflow primary datasource must be configured");
        Assert.notEmpty(properties.getSources(), "At least one workflow datasource must be configured");

        Map<Object, Object> targets = new LinkedHashMap<>();
        properties.getSources().forEach((name, source) -> targets.put(name, createDataSource(name, source)));
        Object primary = targets.get(properties.getPrimary());
        Assert.notNull(primary, "Workflow primary datasource is not present in configured sources");

        WorkflowRoutingDataSource routingDataSource = new WorkflowRoutingDataSource();
        routingDataSource.setTargetDataSources(targets);
        routingDataSource.setDefaultTargetDataSource(primary);
        routingDataSource.setLenientFallback(false);
        return routingDataSource;
    }

    private HikariDataSource createDataSource(String name, WorkflowDataSourceProperties.Source source) {
        Assert.hasText(source.getUrl(), "Workflow datasource URL must be configured: " + name);
        Assert.hasText(source.getUsername(), "Workflow datasource username must be configured: " + name);
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setPoolName("memento-workflow-" + name);
        dataSource.setJdbcUrl(source.getUrl());
        dataSource.setUsername(source.getUsername());
        dataSource.setPassword(source.getPassword());
        dataSource.setDriverClassName(source.getDriverClassName());
        dataSource.setMaximumPoolSize(source.getMaximumPoolSize());
        dataSource.setMinimumIdle(source.getMinimumIdle());
        dataSource.setReadOnly(source.isReadOnly());
        return dataSource;
    }
}
