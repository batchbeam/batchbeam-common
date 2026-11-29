package com.batchbeam.common.sentry;

import io.sentry.Breadcrumb;
import io.sentry.SentryEvent;
import io.sentry.protocol.Message;
import io.sentry.protocol.Request;
import io.sentry.protocol.SentryException;

import java.util.regex.Pattern;

public final class SentryEmailScrubber {

    private static final Pattern EMAIL = Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}");
    private static final Pattern ENCODED_EMAIL = Pattern.compile("[A-Za-z0-9._%+-]+%40[A-Za-z0-9.-]+\\.[A-Za-z]{2,}");
    private static final String MASK = "[email]";

    private SentryEmailScrubber() {
    }

    public static SentryEvent scrub(SentryEvent event) {
        Message message = event.getMessage();
        if (message != null) {
            message.setMessage(mask(message.getMessage()));
            message.setFormatted(mask(message.getFormatted()));
            if (message.getParams() != null) {
                message.setParams(message.getParams().stream().map(SentryEmailScrubber::mask).toList());
            }
        }
        if (event.getExceptions() != null) {
            for (SentryException exception : event.getExceptions()) {
                exception.setValue(mask(exception.getValue()));
            }
        }
        if (event.getBreadcrumbs() != null) {
            for (Breadcrumb breadcrumb : event.getBreadcrumbs()) {
                breadcrumb.setMessage(mask(breadcrumb.getMessage()));
            }
        }
        Request request = event.getRequest();
        if (request != null) {
            request.setUrl(mask(request.getUrl()));
            request.setQueryString(mask(request.getQueryString()));
        }
        return event;
    }

    static String mask(String text) {
        if (text == null) return null;
        String masked = EMAIL.matcher(text).replaceAll(MASK);
        return ENCODED_EMAIL.matcher(masked).replaceAll(MASK);
    }
}
