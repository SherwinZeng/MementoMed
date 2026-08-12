package com.sherwinzeng.mementomed.education.application.common;

/**
 * Application port for resolving backend i18n message keys into learner-facing text.
 *
 * <p>Application services depend on this port instead of Spring's {@code MessageSource} so domain
 * and use-case code stay independent from infrastructure details.</p>
 *
 * @author sherwinzeng <zengxiangruiit@gmail.com>
 */
public interface MessageLocalizer {
    /**
     * Resolves a backend message key according to the current request locale.
     *
     * @param messageKey stable backend i18n key
     * @param args optional message arguments
     * @return localized learner-facing text
     */
    String resolve(String messageKey, Object... args);
}
