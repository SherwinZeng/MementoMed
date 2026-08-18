package com.sherwinzeng.mementomed.workflow.infrastructure.rpc.security;

import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.rpc.Filter;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcContext;
import org.apache.dubbo.rpc.RpcException;

import com.sherwinzeng.mementomed.common.logging.MementoLogContext;
import com.sherwinzeng.mementomed.workflow.contract.admin.catalog.AdminMedicalCatalogRpcService;
import com.sherwinzeng.mementomed.workflow.contract.admin.catalog.AdminWorkflowRpcContract;

/**
 * Rejects administration RPC invocations not originating from the registered Admin application.
 *
 * <p>This filter provides a strict service-topology boundary in addition to the isolated Nacos
 * registry group and versioned Dubbo service group. Production network policy should also permit
 * the Workflow Triple port only from Admin instances.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Slf4j
@Activate(group = CommonConstants.PROVIDER, order = -10000)
public class AdminCallerOnlyRpcFilter implements Filter {
    @Override
    public Result invoke(Invoker<?> invoker, Invocation invocation) throws RpcException {
        if (!AdminMedicalCatalogRpcService.class.getName().equals(invoker.getInterface().getName())) {
            return invoker.invoke(invocation);
        }

        String remoteApplication = RpcContext.getServiceContext().getRemoteApplicationName();
        if (!AdminWorkflowRpcContract.AUTHORIZED_CONSUMER_APPLICATION.equals(remoteApplication)) {
            log.warn("{} Rejected unauthorized Workflow administration RPC. interface={}, method={}, "
                            + "remoteApplication={}, remoteAddress={}",
                    MementoLogContext.LOG_TITLE,
                    invoker.getInterface().getName(),
                    invocation.getMethodName(),
                    remoteApplication,
                    RpcContext.getServiceContext().getRemoteAddressString());
            throw new RpcException(
                    RpcException.FORBIDDEN_EXCEPTION,
                    "Only the memento-admin application may invoke this Workflow service.");
        }
        return invoker.invoke(invocation);
    }
}
