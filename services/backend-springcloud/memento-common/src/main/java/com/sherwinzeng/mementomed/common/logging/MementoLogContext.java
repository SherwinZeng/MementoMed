package com.sherwinzeng.mementomed.common.logging;

import java.util.UUID;

import org.springframework.util.StringUtils;

/**
 * Shared logging context for Memento Med request tracing.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public final class MementoLogContext {
    public static final String LOG_TITLE = "【mingmingzeng@zengxiangruiit@gmail.com】";
    public static final String TRACE_ID_HEADER = "X-Memento-Trace-Id";
    public static final String MDC_TRACE_ID = "traceId";
    public static final String MDC_SERVICE = "service";
    public static final String UNKNOWN = "-";

    private MementoLogContext() {
    }

    /**
     * Reuses a valid incoming trace id or creates a fresh id for the current request.
     *
     * @param incomingTraceId trace id received from an upstream client or gateway
     * @return normalized trace id
     */
    public static String resolveTraceId(String incomingTraceId) {
        if (StringUtils.hasText(incomingTraceId)) {
            return incomingTraceId.trim();
        }
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * Normalizes potentially blank log values.
     *
     * @param value log value
     * @return trimmed value or {@link #UNKNOWN}
     */
    public static String valueOrUnknown(String value) {
        return StringUtils.hasText(value) ? value.trim() : UNKNOWN;
    }
}
