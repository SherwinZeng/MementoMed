package com.sherwinzeng.mementomed.education.infrastructure.i18n;

import java.util.Locale;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import com.sherwinzeng.mementomed.education.application.common.MessageLocalizer;

/**
 * Resolves backend i18n message keys for medical education responses.
 *
 * <p>This component belongs to infrastructure. Domain objects should expose stable keys and must
 * not depend on Spring's {@link MessageSource} directly.</p>
 *
 * @author sherwinzeng <zengxiangruiit@gmail.com>
 */
@Component
public class I18nMessageResolver implements MessageLocalizer {
    private final MessageSource messageSource;

    @Autowired
    public I18nMessageResolver(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    /**
     * Resolves a message using the locale bound to the current request.
     *
     * @param messageKey stable backend message key
     * @param args optional message arguments
     * @return localized message
     */
    @Override
    public String resolve(String messageKey, Object... args) {
        return resolve(messageKey, LocaleContextHolder.getLocale(), args);
    }

    /**
     * Resolves a message using the specified locale.
     *
     * @param messageKey stable backend message key
     * @param locale target locale; Simplified Chinese is used when null
     * @param args optional message arguments
     * @return localized message
     */
    public String resolve(String messageKey, Locale locale, Object... args) {
        Objects.requireNonNull(messageKey, "messageKey must not be null");
        if (messageKey.isBlank()) {
            throw new IllegalArgumentException("messageKey must not be blank");
        }
        Locale targetLocale = locale == null ? Locale.SIMPLIFIED_CHINESE : locale;
        return messageSource.getMessage(messageKey, args, targetLocale);
    }
}
