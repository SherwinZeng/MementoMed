package com.sherwinzeng.mementomed.workflow.infrastructure.datasource;

import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;

/**
 * Routes workflow persistence calls to the datasource selected by the application boundary.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
final class WorkflowRoutingDataSource extends AbstractRoutingDataSource {
    @Override
    protected Object determineCurrentLookupKey() {
        return WorkflowDataSourceContext.current();
    }
}
