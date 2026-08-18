package com.sherwinzeng.mementomed.workflow.contract.admin.catalog;

/**
 * Stable discovery coordinates for administration-only Workflow RPC services.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public final class AdminWorkflowRpcContract {
    public static final String GROUP = "memento-admin";
    public static final String VERSION = "1.0.0";
    public static final String PROTOCOL = "tri";
    public static final String AUTHORIZED_CONSUMER_APPLICATION = "memento-admin";

    private AdminWorkflowRpcContract() {
    }
}
