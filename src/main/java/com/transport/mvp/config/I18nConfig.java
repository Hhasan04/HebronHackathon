package com.transport.mvp.config;

import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

/**
 * Internationalization (i18n) configuration.
 * Supports Arabic (ar) as the default language with English (en) as a fallback.
 *
 * <p>Language is determined by the "Accept-Language" HTTP header.
 * Example: Accept-Language: ar → Arabic messages
 * Example: Accept-Language: en → English messages
 */
@Configuration
public class I18nConfig {

    /**
     * Locale resolver that reads the Accept-Language header.
     * Defaults to Arabic (ar) if no header is present or the requested locale
     * is not in the supported list (ar, en).
     */
    @Bean
    public LocaleResolver localeResolver() {
        AcceptHeaderLocaleResolver resolver = new AcceptHeaderLocaleResolver();
        // Default locale: Arabic — matching the Palestinian context
        resolver.setDefaultLocale(Locale.forLanguageTag("ar"));
        resolver.setSupportedLocales(List.of(
                Locale.forLanguageTag("ar"),
                Locale.ENGLISH
        ));
        return resolver;
    }

    /**
     * Message source configured to load from messages.properties and messages_ar.properties.
     * Uses UTF-8 encoding to properly handle Arabic characters.
     */
    @Bean
    public MessageSource messageSource() {
        ReloadableResourceBundleMessageSource messageSource =
                new ReloadableResourceBundleMessageSource();
        messageSource.setBasename("classpath:messages");
        messageSource.setDefaultEncoding(StandardCharsets.UTF_8.name());
        messageSource.setDefaultLocale(Locale.forLanguageTag("ar"));
        messageSource.setFallbackToSystemLocale(false);
        // Cache messages for 1 hour in production
        messageSource.setCacheSeconds(3600);
        return messageSource;
    }
}
