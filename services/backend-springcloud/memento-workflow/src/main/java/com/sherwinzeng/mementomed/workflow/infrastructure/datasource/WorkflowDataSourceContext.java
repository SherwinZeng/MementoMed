package com.sherwinzeng.mementomed.workflow.infrastructure.datasource;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Thread-bound datasource selection used by the workflow routing datasource.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
final class WorkflowDataSourceContext {
    private static final ThreadLocal<Deque<String>> LOOKUP_KEYS = ThreadLocal.withInitial(ArrayDeque::new);

    private WorkflowDataSourceContext() {
    }

    static void push(String lookupKey) {
        LOOKUP_KEYS.get().push(lookupKey);
    }

    static String current() {
        return LOOKUP_KEYS.get().peek();
    }

    static void pop() {
        Deque<String> keys = LOOKUP_KEYS.get();
        if (!keys.isEmpty()) {
            keys.pop();
        }
        if (keys.isEmpty()) {
            LOOKUP_KEYS.remove();
        }
    }
}
