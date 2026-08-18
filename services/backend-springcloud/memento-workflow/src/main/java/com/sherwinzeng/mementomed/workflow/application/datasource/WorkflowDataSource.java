package com.sherwinzeng.mementomed.workflow.application.datasource;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Application-layer datasource selection interpreted by the infrastructure routing adapter.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface WorkflowDataSource {
    String value();
}
