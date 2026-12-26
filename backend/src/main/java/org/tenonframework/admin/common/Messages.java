package org.tenonframework.admin.common;

import org.tenonframework.web.Context;
import org.tenonframework.web.Request;
import org.tenonframework.web.i18n.I18nAttributes;
import org.tenonframework.web.i18n.I18nConfiguration;
import org.tenonframework.web.i18n.MessageSource;

import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Static facade for request-scoped localized messages.
 *
 * <p>The backing {@link MessageSource} is initialized once at startup from
 * {@link org.tenonframework.admin.config.SecurityBeans}. Locale resolution is case-insensitive
 * for header names because browsers lower-case HTTP header names while the framework's
 * request header lookup is case-sensitive.</p>
 */
public final class Messages {

    private static volatile MessageSource source;
    private static volatile I18nConfiguration configuration;

    private Messages() {
    }

    public static void initialize(MessageSource messageSource) {
        source = messageSource;
        configuration = messageSource == null ? null : messageSource.getConfiguration();
    }

    /**
     * Resolves a message key for the current request locale, with optional MessageFormat arguments.
     */
    public static String get(String key, Object... arguments) {
        if (source == null) {
            return key;
        }
        return source.getMessage(resolveLocale(), key, arguments);
    }

    private static Locale resolveLocale() {
        try {
            Context context = Context.current();
            Request request = context.request();
            String raw = readRawLocale(request);
            if (raw != null) {
                Locale requested = parse(raw);
                if (requested != null) {
                    Locale locale = closest(requested);
                    request.setAttribute(I18nAttributes.LOCALE, locale);
                    context.response().header("Content-Language", locale.toLanguageTag());
                    return locale;
                }
            }
            Object attribute = request.attribute(I18nAttributes.LOCALE);
            if (attribute instanceof Locale) {
                return (Locale) attribute;
            }
        }
        catch (IllegalStateException ignored) {
            // No active request; fall back to the configured default locale.
        }
        return source.currentLocale();
    }

    private static String readRawLocale(Request request) {
        I18nConfiguration config = configuration;
        if (config == null || request == null) {
            return null;
        }
        String paramName = config.getLocaleParameter();
        if (paramName != null) {
            String value = request.query(paramName);
            if (notBlank(value)) {
                return value;
            }
        }
        String headerName = config.getLocaleHeader();
        if (headerName != null) {
            String value = request.header(headerName);
            if (notBlank(value)) {
                return value;
            }
            for (Map.Entry<String, String> entry : request.headers().entrySet()) {
                if (headerName.equalsIgnoreCase(entry.getKey()) && notBlank(entry.getValue())) {
                    return entry.getValue();
                }
            }
        }
        return null;
    }

    private static Locale closest(Locale requested) {
        I18nConfiguration config = configuration;
        if (config == null) {
            return requested;
        }
        List<Locale> supported = config.getSupportedLocales();
        for (Locale candidate : supported) {
            if (candidate.equals(requested)) {
                return candidate;
            }
        }
        for (Locale candidate : supported) {
            if (candidate.getLanguage().equalsIgnoreCase(requested.getLanguage())) {
                return candidate;
            }
        }
        return config.getDefaultLocale();
    }

    private static Locale parse(String raw) {
        String value = raw.trim();
        int comma = value.indexOf(',');
        if (comma >= 0) {
            value = value.substring(0, comma);
        }
        int semicolon = value.indexOf(';');
        if (semicolon >= 0) {
            value = value.substring(0, semicolon);
        }
        return I18nConfiguration.parseLocale(value.trim());
    }

    private static boolean notBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
