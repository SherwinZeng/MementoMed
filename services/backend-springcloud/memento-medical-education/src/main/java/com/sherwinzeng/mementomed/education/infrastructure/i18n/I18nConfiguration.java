package com.sherwinzeng.mementomed.education.infrastructure.i18n;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

/**
 * Internationalization infrastructure for backend-generated medical education messages.
 *
 * <p>The domain layer exposes stable message keys only. Controllers, assemblers, and application
 * services can resolve those keys through {@link I18nMessageResolver} according to the request's
 * {@code Accept-Language} header.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Configuration
public class I18nConfiguration {
    private static final String MESSAGE_BASENAME = "classpath:i18n/messages";

    /**
     * Creates the backend message source used to resolve medical education labels and prompts.
     *
     * @return UTF-8 message source with deterministic locale fallback
     */
    @Bean
    public MessageSource messageSource() {
        ReloadableResourceBundleMessageSource messageSource = new ReloadableResourceBundleMessageSource();
        messageSource.setBasename(MESSAGE_BASENAME);
        messageSource.setDefaultEncoding(StandardCharsets.UTF_8.name());
        messageSource.setFallbackToSystemLocale(false);
        return messageSource;
    }

    /**
     * Uses the request's {@code Accept-Language} header to decide the response language.
     *
     * @return locale resolver supporting Simplified Chinese and US English
     */
    @Bean
    public LocaleResolver localeResolver() {
        AcceptHeaderLocaleResolver localeResolver = new AcceptHeaderLocaleResolver();
        localeResolver.setDefaultLocale(Locale.SIMPLIFIED_CHINESE);
        localeResolver.setSupportedLocales(List.of(Locale.SIMPLIFIED_CHINESE, Locale.US));
        return localeResolver;
    }
}
