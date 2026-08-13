package com.sherwinzeng.mementomed.common.i18n;

/**
 * Defines shared locale-related HTTP headers used across Memento Med services.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public final class MementoLocaleHeaders {
    /**
     * Carries the learner's preferred response language from client to gateway and services.
     */
    public static final String ACCEPT_LANGUAGE = "Accept-Language";

    private MementoLocaleHeaders() {
    }
}
