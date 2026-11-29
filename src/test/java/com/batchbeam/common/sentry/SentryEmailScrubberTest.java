package com.batchbeam.common.sentry;

import io.sentry.Breadcrumb;
import io.sentry.SentryEvent;
import io.sentry.protocol.Message;
import io.sentry.protocol.Request;
import io.sentry.protocol.SentryException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SentryEmailScrubberTest {

    @Test
    void masksEmailsInMessageExceptionBreadcrumbAndRequest() {
        // Given
        SentryEvent event = new SentryEvent();
        Message message = new Message();
        message.setMessage("Send to {} failed");
        message.setFormatted("Send to jane.doe+news@example.com failed");
        message.setParams(List.of("jane.doe+news@example.com"));
        event.setMessage(message);
        SentryException exception = new SentryException();
        exception.setValue("Invalid recipient Bob@Customer.co.uk");
        event.setExceptions(List.of(exception));
        Breadcrumb breadcrumb = new Breadcrumb();
        breadcrumb.setMessage("Bounce for a@b.io");
        event.addBreadcrumb(breadcrumb);
        Request request = new Request();
        request.setQueryString("email=jane%40example.com&page=2");
        event.setRequest(request);

        // When
        SentryEmailScrubber.scrub(event);

        // Then
        assertThat(event.getMessage().getFormatted()).isEqualTo("Send to [email] failed");
        assertThat(event.getMessage().getMessage()).isEqualTo("Send to {} failed");
        assertThat(event.getMessage().getParams()).containsExactly("[email]");
        assertThat(event.getExceptions().getFirst().getValue()).isEqualTo("Invalid recipient [email]");
        assertThat(event.getBreadcrumbs().getFirst().getMessage()).isEqualTo("Bounce for [email]");
        assertThat(event.getRequest().getQueryString()).isEqualTo("email=[email]&page=2");
    }

    @Test
    void leavesTextWithoutEmailsUnchanged() {
        // Given
        String text = "Campaign 3f2a failed after 3 attempts";

        // When
        String masked = SentryEmailScrubber.mask(text);

        // Then
        assertThat(masked).isEqualTo(text);
    }
}
