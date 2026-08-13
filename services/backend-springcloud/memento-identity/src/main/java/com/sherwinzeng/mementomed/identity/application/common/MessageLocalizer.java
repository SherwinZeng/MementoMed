package com.sherwinzeng.mementomed.identity.application.common;

/**
 * Application port for resolving backend i18n message keys into user-facing identity text.
 *
 * <p>Application and interface layers depend on this port instead of Spring's message source so the
 * core use cases stay independent from infrastructure details.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface MessageLocalizer {
    /**
     * Resolves a backend message key according to the current request locale.
     *
     * @param messageKey stable backend i18n key
     * @param args optional message arguments
     * @return localized user-facing text
     */
    String resolve(String messageKey, Object... args);
}
