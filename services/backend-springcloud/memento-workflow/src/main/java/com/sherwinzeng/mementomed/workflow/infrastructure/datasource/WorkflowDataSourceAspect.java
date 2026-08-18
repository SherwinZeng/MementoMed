package com.sherwinzeng.mementomed.workflow.infrastructure.datasource;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.sherwinzeng.mementomed.workflow.application.datasource.WorkflowDataSource;

/**
 * Applies datasource routing before Spring opens the workflow transaction.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Aspect
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class WorkflowDataSourceAspect {
    @Around("@within(com.sherwinzeng.mementomed.workflow.application.datasource.WorkflowDataSource)"
            + " || @annotation(com.sherwinzeng.mementomed.workflow.application.datasource.WorkflowDataSource)")
    public Object route(ProceedingJoinPoint joinPoint) throws Throwable {
        WorkflowDataSource selection = resolveSelection(joinPoint);
        WorkflowDataSourceContext.push(selection.value());
        try {
            return joinPoint.proceed();
        } finally {
            WorkflowDataSourceContext.pop();
        }
    }

    private WorkflowDataSource resolveSelection(ProceedingJoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        WorkflowDataSource methodSelection = AnnotationUtils.findAnnotation(
                signature.getMethod(), WorkflowDataSource.class);
        if (methodSelection != null) {
            return methodSelection;
        }
        WorkflowDataSource typeSelection = AnnotationUtils.findAnnotation(
                joinPoint.getTarget().getClass(), WorkflowDataSource.class);
        if (typeSelection == null) {
            throw new IllegalStateException("Workflow datasource selection is missing");
        }
        return typeSelection;
    }
}
