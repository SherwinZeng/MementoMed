package com.sherwinzeng.mementomed.common.application.i18n;

/**
 * Application port for resolving backend i18n message keys into user-facing text.
 *
 * <p>This port belongs to the shared kernel because every bounded context can expose stable message
 * keys while keeping Spring message infrastructure outside domain and application services.</p>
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
