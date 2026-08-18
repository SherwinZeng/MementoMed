package com.sherwinzeng.mementomed.workflow.infrastructure.datasource;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;

/**
 * Independently credentialed datasource definitions available to internal workflows.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "memento.workflow.datasource")
public class WorkflowDataSourceProperties {
    private String primary = "medicalEducation";
    private Map<String, Source> sources = new LinkedHashMap<>();

    /**
     * Connection and least-privilege pool settings for one logical datasource.
     *
     * @author Sherwin Zeng <zengxiangruiit@gmail.com>
     */
    @Getter
    @Setter
    public static class Source {
        private String url;
        private String username;
        private String password;
        private String driverClassName = "com.mysql.cj.jdbc.Driver";
        private int maximumPoolSize = 10;
        private int minimumIdle = 1;
        private boolean readOnly;
    }
}
